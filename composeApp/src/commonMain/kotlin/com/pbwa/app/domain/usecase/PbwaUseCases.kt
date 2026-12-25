package com.pbwa.app.domain.usecase

import com.pbwa.app.domain.model.AdminMetrics
import com.pbwa.app.domain.model.EventCategory
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.MembershipStatus

/**
 * Pure, testable domain use cases isolated from UI and framework dependencies.
 */
class ComputeAdminMetricsUseCase {
    operator fun invoke(members: List<MemberRecord>): AdminMetrics = AdminMetrics(
        totalMembers = members.size,
        activeCount = members.count { it.status == MembershipStatus.ACTIVE },
        expiringSoonCount = members.count { it.status == MembershipStatus.EXPIRING_SOON },
        inactiveCount = members.count { it.status == MembershipStatus.INACTIVE },
        collectedInr = members.sumOf { m -> m.payments.sumOf { it.amountInr } },
        pendingInr = members.sumOf { it.amountDueInr }
    )
}

class FormatInrUseCase {
    operator fun invoke(amount: Int): String {
        val s = amount.toString()
        if (s.length <= 3) return s
        val last3 = s.takeLast(3)
        var rest = s.dropLast(3)
        val parts = mutableListOf<String>()
        while (rest.length > 2) {
            parts.add(0, rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        if (rest.isNotEmpty()) parts.add(0, rest)
        return parts.joinToString(",") + "," + last3
    }
}

class BuildMemberStatusMessageUseCase(
    private val formatInr: FormatInrUseCase = FormatInrUseCase()
) {
    operator fun invoke(member: MemberRecord): String {
        val dueLine = if (member.amountDueInr > 0) {
            "Pending Due: ₹${formatInr(member.amountDueInr)} (Due date: ${member.nextDueDate})"
        } else {
            "All dues cleared · Next renewal: ${member.nextDueDate}"
        }
        return """
            নমস্কার ${member.fullName},
            Powai Bengali Welfare Association (PBWA)
            — সংস্কৃতি আমাদের বন্ধন —

            Member ID: ${member.id}
            Status: ${member.status.label}
            $dueLine

            For assistance or renewal, contact:
            +91-9820193920 · https://pbwa.in/
        """.trimIndent()
    }
}

class BuildSummaryReportUseCase(
    private val formatInr: FormatInrUseCase = FormatInrUseCase()
) {
    operator fun invoke(metrics: AdminMetrics): String = """
        PBWA Membership Summary
        Powai Bengali Welfare Association

        Total Members: ${metrics.totalMembers}
        Active: ${metrics.activeCount}
        Expiring Soon: ${metrics.expiringSoonCount}
        Inactive / Overdue: ${metrics.inactiveCount}
        Fees Collected: ₹${formatInr(metrics.collectedInr)}
        Pending Dues: ₹${formatInr(metrics.pendingInr)}

        Shared from PBWA Admin Studio
    """.trimIndent()
}

class FilterMembersUseCase {
    operator fun invoke(members: List<MemberRecord>, query: String, statusFilter: String): List<MemberRecord> {
        val q = query.trim().lowercase()
        return members.filter { m ->
            val matchesFilter = when (statusFilter) {
                "Active" -> m.status == MembershipStatus.ACTIVE
                "Expiring" -> m.status == MembershipStatus.EXPIRING_SOON
                "Inactive" -> m.status == MembershipStatus.INACTIVE
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                m.fullName.lowercase().contains(q) ||
                m.id.lowercase().contains(q) ||
                m.phone.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }
}

class FilterEventsUseCase {
    operator fun invoke(events: List<EventItem>, filter: String): List<EventItem> = when (filter) {
        "All" -> events
        "Upcoming" -> events.filter { !it.isPast }
        "Past" -> events.filter { it.isPast }
        "Cultural" -> events.filter { it.category == EventCategory.CULTURAL }
        "Social" -> events.filter { it.category == EventCategory.SOCIAL }
        else -> events.filter {
            it.customTypeLabel?.equals(filter, ignoreCase = true) == true
        }
    }
}

/**
 * Convenience helper for Compose display formatting.
 */
fun formatInr(amount: Int): String = FormatInrUseCase()(amount)
