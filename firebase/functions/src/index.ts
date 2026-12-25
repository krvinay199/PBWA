import * as admin from "firebase-admin";
import { onSchedule } from "firebase-functions/v2/scheduler";
import { onCall, HttpsError } from "firebase-functions/v2/https";
import { onDocumentCreated } from "firebase-functions/v2/firestore";

admin.initializeApp();
const db = admin.firestore();
const REGION = "asia-south1"; // Mumbai — lowest latency for Powai/Mumbai members

/**
 * Daily automated membership renewal check & reminder engine (09:00 AM IST).
 * Requires Firebase Blaze plan for Cloud Scheduler + Functions deployment.
 */
export const checkMembershipDues = onSchedule(
  {
    schedule: "0 9 * * *",
    timeZone: "Asia/Kolkata",
    region: REGION,
  },
  async () => {
    const now = new Date();
    const rulesSnap = await db.collection("reminderRules").where("enabled", "==", true).get();
    const rules = rulesSnap.docs.map((d) => ({ id: d.id, ...(d.data() as ReminderRuleDoc) }));

    const membersSnap = await db.collection("members").get();
    const batch = db.batch();

    for (const doc of membersSnap.docs) {
      const m = doc.data() as MemberDoc;
      if (!m.nextDueDate) continue;

      const due = new Date(m.nextDueDate);
      const diffDays = Math.ceil((due.getTime() - now.getTime()) / (1000 * 60 * 60 * 24));

      // Keep membership status synchronized automatically
      const nextStatus =
        m.amountDueInr <= 0
          ? "ACTIVE"
          : diffDays < 0
            ? "INACTIVE"
            : diffDays <= 30
              ? "EXPIRING_SOON"
              : "ACTIVE";

      if (nextStatus !== m.status) {
        batch.update(doc.ref, { status: nextStatus, updatedAt: admin.firestore.FieldValue.serverTimestamp() });
      }

      if (m.amountDueInr <= 0) continue;

      for (const rule of rules) {
        if (diffDays !== rule.daysBeforeDue) continue;

        const dedupeKey = `${doc.id}_${rule.id}_${due.toISOString().slice(0, 10)}`;
        const existingLog = await db.collection("reminderLogs").doc(dedupeKey).get();
        if (existingLog.exists) continue;

        const body = rule.messageTemplate
          .replace("{name}", m.fullName)
          .replace("{id}", doc.id)
          .replace("{dueDate}", due.toDateString())
          .replace("{amount}", String(m.amountDueInr));

        let status = "Skipped (no token)";
        if (m.authUid && rule.pushEnabled) {
          const userSnap = await db.collection("users").doc(m.authUid).get();
          const tokens: string[] = (userSnap.data()?.fcmTokens ?? []) as string[];
          if (tokens.length > 0) {
            await admin.messaging().sendEachForMulticast({
              tokens,
              notification: {
                title: "PBWA Membership Reminder",
                body,
              },
              data: { type: "membership_reminder", memberId: doc.id },
            });
            status = "Delivered";
          }
        }

        batch.set(db.collection("reminderLogs").doc(dedupeKey), {
          memberId: doc.id,
          memberName: m.fullName,
          ruleId: rule.id,
          ruleTitle: rule.title,
          channel: "FCM Push",
          status,
          sentAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      }
    }

    await batch.commit();
  }
);

/**
 * Push notification broadcast when an Admin publishes a new Notice.
 */
export const onNoticeCreated = onDocumentCreated(
  { document: "notices/{noticeId}", region: REGION },
  async (event) => {
    const data = event.data?.data();
    if (!data) return;

    const topic =
      data.audience === "Expiring Members"
        ? "expiring_members"
        : data.audience === "Active Members"
          ? "active_members"
          : "all_members";

    await admin.messaging().send({
      topic,
      notification: {
        title: String(data.title ?? "New PBWA Notice"),
        body: String(data.body ?? "").slice(0, 140),
      },
      data: { type: "notice", noticeId: event.params.noticeId },
    });
  }
);

/**
 * Admin-only callable to assign/revoke committee admin role via Auth Custom Claims.
 * Bootstrap the very first super-admin once via Admin SDK script outside client code.
 */
export const setUserRole = onCall({ region: REGION }, async (request) => {
  if (request.auth?.token.role !== "admin") {
    throw new HttpsError("permission-denied", "Only committee admins can modify roles.");
  }
  const { targetUid, role } = request.data as { targetUid?: string; role?: "admin" | "member" };
  if (!targetUid || (role !== "admin" && role !== "member")) {
    throw new HttpsError("invalid-argument", "Provide valid targetUid and role ('admin' | 'member').");
  }
  await admin.auth().setCustomUserClaims(targetUid, { role });
  await db.collection("users").doc(targetUid).set({ role }, { merge: true });
  return { ok: true, targetUid, role };
});

interface ReminderRuleDoc {
  title: string;
  daysBeforeDue: number;
  enabled: boolean;
  pushEnabled: boolean;
  messageTemplate: string;
}

interface MemberDoc {
  fullName: string;
  authUid?: string;
  status: string;
  amountDueInr: number;
  nextDueDate?: string;
}
