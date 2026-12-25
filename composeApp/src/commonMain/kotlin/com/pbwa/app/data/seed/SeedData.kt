package com.pbwa.app.data.seed

import com.pbwa.app.domain.model.DynamicForm
import com.pbwa.app.domain.model.EventCategory
import com.pbwa.app.domain.model.EventItem
import com.pbwa.app.domain.model.EventVisualKey
import com.pbwa.app.domain.model.FestivalDaySchedule
import com.pbwa.app.domain.model.FormFieldDef
import com.pbwa.app.domain.model.FormFieldType
import com.pbwa.app.domain.model.FormSubmission
import com.pbwa.app.domain.model.HomeConfig
import com.pbwa.app.domain.model.InitiativeItem
import com.pbwa.app.domain.model.MemberRecord
import com.pbwa.app.domain.model.MembershipStatus
import com.pbwa.app.domain.model.NewsletterItem
import com.pbwa.app.domain.model.NoticeItem
import com.pbwa.app.domain.model.NoticeType
import com.pbwa.app.domain.model.PaymentRecord
import com.pbwa.app.domain.model.PbwaSnapshot
import com.pbwa.app.domain.model.ReminderLog
import com.pbwa.app.domain.model.ReminderRule
import com.pbwa.app.domain.model.ScheduleSlot
import com.pbwa.app.domain.model.SouvenirEdition

object SeedData {
    fun initialSnapshot(): PbwaSnapshot {
        val initiatives = listOf(
            InitiativeItem(
                id = "init-mss",
                title = "Mission Swayam Siddha",
                bengaliTag = "স্বয়ং সিদ্ধা",
                summary = "Grassroots vocational training & financial empowerment for underprivileged women in and around Powai.",
                visualKey = EventVisualKey.SOCIAL
            ),
            InitiativeItem(
                id = "init-wash",
                title = "Project WASH",
                bengaliTag = "স্বাস্থ্য ও শিক্ষা",
                summary = "Clean drinking water, sanitation infrastructure & hygiene awareness across partner schools.",
                visualKey = EventVisualKey.SOCIAL
            ),
            InitiativeItem(
                id = "init-talasari",
                title = "Talasari Breakfast Project",
                bengaliTag = "সেবা ও সহায়তা",
                summary = "Expanding nutritious daily school breakfast programs & village upliftment initiatives.",
                visualKey = EventVisualKey.GALLERY_UTSAV
            ),
            InitiativeItem(
                id = "init-culture",
                title = "Cultural Harmony",
                bengaliTag = "সাংস্কৃতিক অনুষ্ঠান",
                summary = "Rabindra Sangeet, Chhou dance, classical evenings, theatre & community youth showcases.",
                visualKey = EventVisualKey.CULTURAL
            )
        )

        val members = listOf(
            MemberRecord(
                id = "PBWA-2026-0142",
                fullName = "Anirban Chatterjee",
                phone = "+91 98201 44102",
                email = "anirban.c@example.com",
                membershipType = "Annual Family Member",
                status = MembershipStatus.ACTIVE,
                annualFeeInr = 8000,
                amountDueInr = 0,
                joinedYear = 2018,
                lastPaidDate = "14 Jan 2026",
                nextDueDate = "31 Dec 2027",
                daysUntilDue = 376,
                householdSize = 4,
                wardOrBlock = "Verona, Hiranandani Gardens",
                payments = listOf(
                    PaymentRecord("PAY-9021", "PBWA-2026-0142", "2026–27", 8000, "UPI", "UPI4018293104", "14 Jan 2026"),
                    PaymentRecord("PAY-7104", "PBWA-2026-0142", "2025–26", 8000, "UPI", "UPI3098127712", "19 Jan 2025")
                )
            ),
            MemberRecord(
                id = "PBWA-2026-0188",
                fullName = "Deboshree Mukherjee",
                phone = "+91 98204 55219",
                email = "deboshree.m@example.com",
                membershipType = "Annual Family Member",
                status = MembershipStatus.EXPIRING_SOON,
                annualFeeInr = 8000,
                amountDueInr = 8000,
                joinedYear = 2021,
                lastPaidDate = "28 Dec 2025",
                nextDueDate = "28 Dec 2026",
                daysUntilDue = 8,
                householdSize = 3,
                wardOrBlock = "Avalon, Hiranandani Gardens",
                payments = listOf(
                    PaymentRecord("PAY-8044", "PBWA-2026-0188", "2025–26", 8000, "Bank Transfer", "NEFT5548102", "28 Dec 2025")
                )
            ),
            MemberRecord(
                id = "PBWA-2026-0095",
                fullName = "Sourav Banerjee",
                phone = "+91 98199 20811",
                email = "sourav.b@example.com",
                membershipType = "Annual Family Member",
                status = MembershipStatus.EXPIRING_SOON,
                annualFeeInr = 8000,
                amountDueInr = 4000,
                joinedYear = 2015,
                lastPaidDate = "10 Jan 2026",
                nextDueDate = "05 Jan 2027",
                daysUntilDue = 16,
                householdSize = 5,
                wardOrBlock = "Turin, Hiranandani Gardens",
                payments = listOf(
                    PaymentRecord("PAY-8812", "PBWA-2026-0095", "2026–27 (Part)", 4000, "UPI", "UPI8812093412", "10 Jan 2026")
                )
            ),
            MemberRecord(
                id = "PBWA-2026-0211",
                fullName = "Rina Sen Gupta",
                phone = "+91 98670 33198",
                email = "rina.sg@example.com",
                membershipType = "Annual Family Member",
                status = MembershipStatus.INACTIVE,
                annualFeeInr = 8000,
                amountDueInr = 8000,
                joinedYear = 2020,
                lastPaidDate = "12 Nov 2024",
                nextDueDate = "30 Nov 2026",
                daysUntilDue = -20,
                householdSize = 2,
                wardOrBlock = "Lake Homes, Powai",
                payments = listOf(
                    PaymentRecord("PAY-6290", "PBWA-2026-0211", "2024–25", 8000, "Cash", "RCP-1142", "12 Nov 2024")
                )
            ),
            MemberRecord(
                id = "PBWA-2026-0244",
                fullName = "Subhankar Roy",
                phone = "+91 99201 77420",
                email = "subhankar.r@example.com",
                membershipType = "New Member (+Joining)",
                status = MembershipStatus.INACTIVE,
                annualFeeInr = 12000,
                amountDueInr = 12000,
                joinedYear = 2026,
                lastPaidDate = "Pending",
                nextDueDate = "15 Dec 2026",
                daysUntilDue = -5,
                householdSize = 3,
                wardOrBlock = "Nahar Amrit Shakti",
                payments = emptyList()
            ),
            MemberRecord(
                id = "PBWA-2026-0117",
                fullName = "Priyanka Bose",
                phone = "+91 98211 66405",
                email = "priyanka.b@example.com",
                membershipType = "Annual Family Member",
                status = MembershipStatus.ACTIVE,
                annualFeeInr = 8000,
                amountDueInr = 0,
                joinedYear = 2019,
                lastPaidDate = "05 Feb 2026",
                nextDueDate = "05 Feb 2027",
                daysUntilDue = 47,
                householdSize = 4,
                wardOrBlock = "Glen Classic, Powai",
                payments = listOf(
                    PaymentRecord("PAY-9110", "PBWA-2026-0117", "2026–27", 8000, "UPI", "UPI7712300192", "05 Feb 2026")
                )
            ),
            MemberRecord(
                id = "PBWA-2026-0163",
                fullName = "Arindam Dutta",
                phone = "+91 98331 55209",
                email = "arindam.d@example.com",
                membershipType = "Patron Member",
                status = MembershipStatus.ACTIVE,
                annualFeeInr = 15000,
                amountDueInr = 0,
                joinedYear = 2012,
                lastPaidDate = "01 Mar 2026",
                nextDueDate = "01 Mar 2027",
                daysUntilDue = 71,
                householdSize = 4,
                wardOrBlock = "Octavius, Hiranandani Gardens",
                payments = listOf(
                    PaymentRecord("PAY-9204", "PBWA-2026-0163", "2026–27", 15000, "Bank Transfer", "RTGS90817263", "01 Mar 2026")
                )
            ),
            MemberRecord(
                id = "PBWA-2026-0205",
                fullName = "Maitreyi Ghosh",
                phone = "+91 97690 88214",
                email = "maitreyi.g@example.com",
                membershipType = "Annual Family Member",
                status = MembershipStatus.EXPIRING_SOON,
                annualFeeInr = 8000,
                amountDueInr = 8000,
                joinedYear = 2022,
                lastPaidDate = "22 Dec 2025",
                nextDueDate = "22 Dec 2026",
                daysUntilDue = 2,
                householdSize = 2,
                wardOrBlock = "Emerald Isle, Powai",
                payments = listOf(
                    PaymentRecord("PAY-8002", "PBWA-2026-0205", "2025–26", 8000, "UPI", "UPI1029384756", "22 Dec 2025")
                )
            )
        )

        val events = listOf(
            EventItem(
                id = "ev-saraswati",
                title = "Saraswati Puja & Haatekhori",
                bengaliSubtitle = "সরস্বতী পূজা ও হাতেখড়ি",
                category = EventCategory.UPCOMING,
                isPast = false,
                dateDisplay = "11 Feb 2027",
                timeDisplay = "08:00 AM – 04:00 PM",
                venue = "Powai Community Hall, Hiranandani",
                description = "Join families across Powai for traditional Pushpanjali, children's Haatekhori ceremony, community khichuri bhog, and afternoon Rabindra Sangeet.",
                visualKey = EventVisualKey.PUJO,
                rsvpCount = 186,
                highlights = listOf("Morning Pushpanjali", "Haatekhori for Kids", "Community Bhog", "Youth Recitation")
            ),
            EventItem(
                id = "ev-ceo-walk",
                title = "Powai Community Power Walk",
                bengaliSubtitle = "সমাজ কল্যাণ পদযাত্রা",
                category = EventCategory.SOCIAL,
                isPast = false,
                dateDisplay = "24 Jan 2027",
                timeDisplay = "06:30 AM – 09:00 AM",
                venue = "Heritage Garden Loop, Powai",
                description = "Annual charity walk raising funds for Mission Swayam Siddha and Talasari school breakfast initiatives.",
                visualKey = EventVisualKey.SOCIAL,
                rsvpCount = 142,
                highlights = listOf("5 km Scenic Loop", "Health Check Camp", "NGO Partner Stalls")
            ),
            EventItem(
                id = "ev-pujo-2027",
                title = "Times Powai Sarvajanin Durgotsav",
                bengaliSubtitle = "শারদোৎসব ২০২৭",
                category = EventCategory.UPCOMING,
                isPast = false,
                dateDisplay = "10 – 15 Oct 2027",
                timeDisplay = "All Day Festivities",
                venue = "MCGM Ground, Hiranandani Gardens",
                description = "One of Mumbai's most iconic eco-conscious Durga Puja celebrations — traditional maatir saaj idol, live concerts, cultural productions, and grand community bhog.",
                visualKey = EventVisualKey.GALLERY_PUJO,
                rsvpCount = 640,
                highlights = listOf("Mahalaya to Dashami", "Eco-friendly Idol", "Live Cultural Evenings", "Sindoor Khela"),
                daySchedules = listOf(
                    FestivalDaySchedule(
                        dayLabel = "Shasthi",
                        bengaliDay = "মহাষষ্ঠী",
                        dateDisplay = "Day 1",
                        slots = listOf(
                            ScheduleSlot("09:30 AM", "Kalparambha & Bodhon", "কল্পারম্ভ ও বোধন", "Ritual"),
                            ScheduleSlot("06:30 PM", "Amantran & Adhivas", "আমন্ত্রণ ও অধিবাস", "Ritual"),
                            ScheduleSlot("07:30 PM", "Sandhya Arati & Dhak", "সন্ধ্যা আরতি ও ঢাক", "Arati"),
                            ScheduleSlot("08:30 PM", "Opening Cultural Sandhya", "উদ্বোধনী সাংস্কৃতিক সন্ধ্যা", "Cultural")
                        )
                    ),
                    FestivalDaySchedule(
                        dayLabel = "Saptami",
                        bengaliDay = "মহাসপ্তমী",
                        dateDisplay = "Day 2",
                        slots = listOf(
                            ScheduleSlot("07:30 AM", "Navapatrika Snan & Pravesh", "নবপত্রিকা স্নান ও প্রবেশ", "Ritual"),
                            ScheduleSlot("09:30 AM", "Maha Saptami Pushpanjali", "মহাসপ্তমী পুষ্পাঞ্জলি", "Ritual"),
                            ScheduleSlot("01:00 PM", "Community Bhog Prasad", "সর্বজনীন ভোগ প্রসাদ", "Bhog"),
                            ScheduleSlot("07:00 PM", "Sandhya Arati", "সন্ধ্যা আরতি", "Arati"),
                            ScheduleSlot("08:00 PM", "Rabindra Nritya & Band Night", "রবীন্দ্র নৃত্য ও গানের সন্ধ্যা", "Cultural")
                        )
                    ),
                    FestivalDaySchedule(
                        dayLabel = "Ashtami",
                        bengaliDay = "মহাষ্টমী",
                        dateDisplay = "Day 3",
                        slots = listOf(
                            ScheduleSlot("08:30 AM", "Maha Ashtami Puja & Pushpanjali", "মহাষ্টমী পূজা ও পুষ্পাঞ্জলি", "Ritual"),
                            ScheduleSlot("11:30 AM", "Kumari Puja", "কুমারী পূজা", "Ritual"),
                            ScheduleSlot("01:00 PM", "Ananda Bazaar & Bhog", "আনন্দবাজার ও ভোগ প্রসাদ", "Bhog"),
                            ScheduleSlot("05:15 PM", "Sandhi Puja (108 Pradeep)", "সন্ধিপূজা ও ১০৮ প্রদীপ", "Highlight"),
                            ScheduleSlot("08:00 PM", "Dhunuchi Naach & Cultural Program", "ধুনুচি নাচ ও সাংস্কৃতিক অনুষ্ঠান", "Cultural")
                        )
                    ),
                    FestivalDaySchedule(
                        dayLabel = "Navami",
                        bengaliDay = "মহানবমী",
                        dateDisplay = "Day 4",
                        slots = listOf(
                            ScheduleSlot("09:00 AM", "Maha Navami Puja & Pushpanjali", "মহানবমী পূজা ও পুষ্পাঞ্জলি", "Ritual"),
                            ScheduleSlot("11:30 AM", "Maha Homa & Yajna", "মহা হোম ও যজ্ঞ", "Ritual"),
                            ScheduleSlot("01:00 PM", "Grand Navami Bhog", "মহানবমী ভোগ প্রসাদ", "Bhog"),
                            ScheduleSlot("07:00 PM", "Sandhya Arati & Dhak Contest", "সন্ধ্যা আরতি ও ঢাক প্রতিযোগিতা", "Arati"),
                            ScheduleSlot("08:30 PM", "Celebrity Concert & Finale", "তারকা কনসার্ট ও সমাপনী সন্ধ্যা", "Cultural")
                        )
                    ),
                    FestivalDaySchedule(
                        dayLabel = "Dashami",
                        bengaliDay = "বিজয়া দশমী",
                        dateDisplay = "Day 5",
                        slots = listOf(
                            ScheduleSlot("09:00 AM", "Dashami Puja & Darpan Visarjan", "দশমী পূজা ও দর্পণ বিসর্জন", "Ritual"),
                            ScheduleSlot("11:00 AM", "Debi Boron & Sindoor Khela", "দেবী বরণ ও সিঁদুর খেলা", "Highlight"),
                            ScheduleSlot("03:30 PM", "Shobha Yatra & Immersion Procession", "শোভাযাত্রা ও প্রতিমা নিরঞ্জন", "Procession"),
                            ScheduleSlot("07:30 PM", "Shubho Bijoya Sammilani & Mishti", "শুভ বিজয়া সম্মিলনী ও মিষ্টিমুখ", "Community")
                        )
                    )
                )
            ),
            EventItem(
                id = "ev-pujo-2026",
                title = "Powai Durgotsav 2026 Recap",
                bengaliSubtitle = "শারদোৎসব ২০২৬ স্মৃতিচারণা",
                category = EventCategory.PAST,
                isPast = true,
                dateDisplay = "20 – 24 Oct 2026",
                timeDisplay = "5-Day Festival",
                venue = "MCGM Ground, Powai",
                description = "Over a million devotees celebrated Bengal's heritage in Mumbai with Chhou folk performances, Sandhi Aarti, and zero-toxic clay craftsmanship.",
                visualKey = EventVisualKey.GALLERY_UTSAV,
                rsvpCount = 910,
                highlights = listOf("Chhou Dance & Dhamsha Madol", "15,000+ Bhog Meals", "Women's Empowerment Theme")
            ),
            EventItem(
                id = "ev-rabindra-2026",
                title = "Noboborsho Cultural Sandhya",
                bengaliSubtitle = "শুভ নববর্ষ সাংস্কৃতিক সন্ধ্যা",
                category = EventCategory.CULTURAL,
                isPast = true,
                dateDisplay = "18 Apr 2026",
                timeDisplay = "06:30 PM Onwards",
                venue = "Hiranandani Auditorium, Powai",
                description = "An evening of classical music, Rabindra Nritya, Bengali drama, and festive adda welcoming Poila Boishakh.",
                visualKey = EventVisualKey.CULTURAL,
                rsvpCount = 310,
                highlights = listOf("Rabindra Nritya", "Short Bengali Play", "Traditional Dinner")
            )
        )

        val notices = listOf(
            NoticeItem(
                id = "not-1",
                title = "Annual Membership Renewal 2027 Open",
                body = "নমস্কার! The 2027 annual membership cycle is now open. Existing families may renew at ₹8,000 and new applicants at ₹8,000 + ₹4,000 one-time joining fee. Applications are reviewed by the managing committee.",
                type = NoticeType.MEMBERSHIP_FEE,
                postedDate = "18 Dec 2026",
                audience = "All Members",
                pinned = true
            ),
            NoticeItem(
                id = "not-2",
                title = "Membership Expiring Within 30 Days",
                body = "Members whose renewal date falls between 20 Dec 2026 and 19 Jan 2027 will receive automated reminders. Please share payment ref via the app or WhatsApp desk to keep your digital card active.",
                type = NoticeType.EXPIRY_ALERT,
                postedDate = "16 Dec 2026",
                audience = "Expiring Members",
                pinned = true
            ),
            NoticeItem(
                id = "not-3",
                title = "Saraswati Puja Volunteer Call",
                body = "We welcome volunteers for Pushpanjali arrangements, Haatekhori desk, and bhog distribution. Please submit the RSVP & volunteer form before 31 Jan 2027.",
                type = NoticeType.EVENT,
                postedDate = "12 Dec 2026",
                audience = "All Members",
                isRead = true
            ),
            NoticeItem(
                id = "not-4",
                title = "Mission Swayam Siddha Winter Drive",
                body = "Thank you for supporting our women's livelihood workshops this quarter. Next exhibition showcase will be held during the January Power Walk.",
                type = NoticeType.GENERAL,
                postedDate = "05 Dec 2026",
                audience = "Public & Members",
                isRead = true
            )
        )

        val forms = listOf(
            DynamicForm(
                id = "form-renewal-2027",
                title = "Membership Renewal / New Application",
                bengaliSubtitle = "সদস্যপদ নবায়ন ও নতুন আবেদন",
                description = "Apply for new PBWA family membership or renew your 2027 annual cycle. Committee approval confirmation follows within 7 days.",
                type = NoticeType.MEMBERSHIP_FEE,
                deadline = "31 Jan 2027",
                feeAmountInr = 8000,
                fields = listOf(
                    FormFieldDef("f-name", "Applicant Full Name", FormFieldType.TEXT),
                    FormFieldDef("f-phone", "Mobile Number", FormFieldType.PHONE),
                    FormFieldDef(
                        "f-type",
                        "Application Type",
                        FormFieldType.DROPDOWN,
                        options = listOf("Renewal (₹8,000)", "New Member (₹8,000 + ₹4,000 Joining)")
                    ),
                    FormFieldDef("f-vol", "Interested in volunteering for events?", FormFieldType.YES_NO, required = false)
                ),
                submissions = listOf(
                    FormSubmission(
                        id = "sub-1",
                        formId = "form-renewal-2027",
                        memberName = "Deboshree Mukherjee",
                        memberPhone = "+91 98204 55219",
                        submittedDate = "17 Dec 2026",
                        answers = mapOf(
                            "f-name" to "Deboshree Mukherjee",
                            "f-phone" to "+91 98204 55219",
                            "f-type" to "Renewal (₹8,000)",
                            "f-vol" to "Yes"
                        )
                    ),
                    FormSubmission(
                        id = "sub-2",
                        formId = "form-renewal-2027",
                        memberName = "Sourav Banerjee",
                        memberPhone = "+91 98192 33410",
                        submittedDate = "19 Dec 2026",
                        answers = mapOf(
                            "f-name" to "Sourav Banerjee",
                            "f-phone" to "+91 98192 33410",
                            "f-type" to "Renewal (₹8,000)",
                            "f-vol" to "No"
                        )
                    ),
                    FormSubmission(
                        id = "sub-3",
                        formId = "form-renewal-2027",
                        memberName = "Rina Sen Gupta",
                        memberPhone = "+91 99201 77842",
                        submittedDate = "20 Dec 2026",
                        answers = mapOf(
                            "f-name" to "Rina Sen Gupta",
                            "f-phone" to "+91 99201 77842",
                            "f-type" to "New Member (₹8,000 + ₹4,000 Joining)",
                            "f-vol" to "Yes"
                        )
                    )
                )
            ),
            DynamicForm(
                id = "form-saraswati-rsvp",
                title = "Saraswati Puja Bhog & Haatekhori RSVP",
                bengaliSubtitle = "সরস্বতী পূজা অংশগ্রহণ ফর্ম",
                description = "Help our committee plan community bhog plates and Haatekhori slates for children.",
                type = NoticeType.EVENT,
                deadline = "04 Feb 2027",
                fields = listOf(
                    FormFieldDef("r-name", "Family Head Name", FormFieldType.TEXT),
                    FormFieldDef("r-count", "Number of Attendees", FormFieldType.DROPDOWN, options = listOf("1–2", "3–4", "5+")),
                    FormFieldDef("r-kid", "Registering child for Haatekhori?", FormFieldType.YES_NO)
                ),
                submissions = listOf(
                    FormSubmission(
                        id = "sub-rsvp-1",
                        formId = "form-saraswati-rsvp",
                        memberName = "Anirban Chatterjee",
                        memberPhone = "+91 98201 44102",
                        submittedDate = "18 Dec 2026",
                        answers = mapOf(
                            "r-name" to "Anirban Chatterjee",
                            "r-count" to "3–4",
                            "r-kid" to "Yes"
                        )
                    ),
                    FormSubmission(
                        id = "sub-rsvp-2",
                        formId = "form-saraswati-rsvp",
                        memberName = "Priyanka Bose",
                        memberPhone = "+91 98330 61204",
                        submittedDate = "20 Dec 2026",
                        answers = mapOf(
                            "r-name" to "Priyanka Bose",
                            "r-count" to "1–2",
                            "r-kid" to "No"
                        )
                    )
                )
            )
        )

        val reminderRules = listOf(
            ReminderRule(
                id = "rule-30",
                title = "30 Days Before Renewal",
                daysBeforeDue = 30,
                enabled = true,
                pushEnabled = true,
                whatsAppTemplateEnabled = true,
                messageTemplate = "নমস্কার {name}, your PBWA membership ({id}) is due for renewal on {dueDate} (₹{amount}). Warm regards — PBWA."
            ),
            ReminderRule(
                id = "rule-7",
                title = "7 Days Before Renewal",
                daysBeforeDue = 7,
                enabled = true,
                pushEnabled = true,
                whatsAppTemplateEnabled = true,
                messageTemplate = "নমস্কার {name}, friendly reminder: your PBWA membership renews in 7 days on {dueDate}. Amount due: ₹{amount}."
            ),
            ReminderRule(
                id = "rule-1",
                title = "1 Day Before Due Date",
                daysBeforeDue = 1,
                enabled = true,
                pushEnabled = true,
                whatsAppTemplateEnabled = false,
                messageTemplate = "নমস্কার {name}, tomorrow ({dueDate}) is the renewal date for PBWA membership {id}. Due: ₹{amount}."
            ),
            ReminderRule(
                id = "rule-overdue",
                title = "Overdue Follow-up (+7 Days)",
                daysBeforeDue = -7,
                enabled = true,
                pushEnabled = true,
                whatsAppTemplateEnabled = true,
                messageTemplate = "নমস্কার {name}, your PBWA membership ({id}) expired on {dueDate}. Renew ₹{amount} anytime to restore active status."
            )
        )

        val logs = listOf(
            ReminderLog("log-1", "Maitreyi Ghosh", "FCM Push", "7 Days Before Renewal", "Today, 09:00 AM", "Delivered"),
            ReminderLog("log-2", "Deboshree Mukherjee", "FCM Push", "7 Days Before Renewal", "Yesterday, 09:00 AM", "Delivered"),
            ReminderLog("log-3", "Rina Sen Gupta", "WhatsApp Share", "Overdue Follow-up (+7 Days)", "17 Dec, 06:40 PM", "Opened"),
            ReminderLog("log-4", "Sourav Banerjee", "FCM Push", "30 Days Before Renewal", "15 Dec, 09:00 AM", "Delivered")
        )

        val souvenirs = listOf(
            SouvenirEdition(
                id = "parichay-2026",
                year = 2026,
                title = "Parichay 2026",
                subtitle = "Give Peace a Chance · Latest edition of the PBWA Parichay souvenir.",
                flipbookUrl = "https://pbwa.in/flipbooks/2026/",
                pdfUrl = "https://pbwa.in/flipbooks/2026/flipbook.pdf",
                isLatest = true
            ),
            SouvenirEdition(
                id = "parichay-2025",
                year = 2025,
                title = "Parichay 2025",
                subtitle = "Annual Durgotsav Edition",
                flipbookUrl = "https://pbwa.in/flipbooks/2025/",
                pdfUrl = "https://pbwa.in/flipbooks/2025/flipbook.pdf"
            ),
            SouvenirEdition(
                id = "parichay-2024",
                year = 2024,
                title = "Parichay 2024",
                subtitle = "Annual Durgotsav Edition",
                flipbookUrl = "https://pbwa.in/flipbooks/2024/",
                pdfUrl = "https://pbwa.in/flipbooks/2024/flipbook.pdf"
            ),
            SouvenirEdition(
                id = "parichay-2023",
                year = 2023,
                title = "Parichay 2023",
                subtitle = "Annual Durgotsav Edition",
                flipbookUrl = "https://pbwa.in/flipbooks/2023/",
                pdfUrl = "https://pbwa.in/flipbooks/2023/flipbook.pdf"
            ),
            SouvenirEdition(
                id = "parichay-2022",
                year = 2022,
                title = "Parichay 2022",
                subtitle = "Annual Durgotsav Edition",
                flipbookUrl = "https://pbwa.in/flipbooks/2022/",
                pdfUrl = "https://pbwa.in/flipbooks/2022/flipbook.pdf"
            ),
            SouvenirEdition(
                id = "parichay-2021",
                year = 2021,
                title = "Parichay 2021",
                subtitle = "Annual Durgotsav Edition",
                flipbookUrl = "https://pbwa.in/flipbooks/2021/",
                pdfUrl = "https://pbwa.in/flipbooks/2021/flipbook.pdf"
            )
        )

        val newsletters = listOf(
            NewsletterItem(
                id = "potri-jun-2023",
                title = "PBWA Potri Newsletter",
                issueDate = "June 2023",
                pdfUrl = "https://pbwa.in/wp-content/uploads/2023/07/PBWA-newsletter-June.pdf"
            ),
            NewsletterItem(
                id = "potri-mar-2023",
                title = "PBWA Potri Newsletter",
                issueDate = "March 2023",
                pdfUrl = "https://pbwa.in/wp-content/uploads/2023/07/PBWA-newsletter-march-23.pdf"
            )
        )

        return PbwaSnapshot(
            homeConfig = HomeConfig(initiatives = initiatives),
            members = members,
            events = events,
            notices = notices,
            forms = forms,
            reminderRules = reminderRules,
            reminderLogs = logs,
            souvenirs = souvenirs,
            newsletters = newsletters
        )
    }
}
