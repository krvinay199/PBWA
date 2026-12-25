package com.pbwa.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pbwa.app.domain.model.AppTab
import com.pbwa.app.domain.model.UserRole
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.presentation.mvi.PbwaEffect
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaStore
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.theme.PbwaTheme
import com.pbwa.app.ui.components.AdminPreviewBanner
import com.pbwa.app.ui.components.FloatingPbwaBottomBar
import com.pbwa.app.ui.screens.AddMemberBottomSheet
import com.pbwa.app.ui.screens.AdminContentScreen
import com.pbwa.app.ui.screens.AdminDashboardScreen
import com.pbwa.app.ui.screens.AdminMembersScreen
import com.pbwa.app.ui.screens.AdminRemindersScreen
import com.pbwa.app.ui.screens.AdminScheduleEditorScreen
import com.pbwa.app.ui.screens.AuthScreen
import com.pbwa.app.ui.screens.ContactUsBottomSheet
import com.pbwa.app.ui.screens.EventScheduleScreen
import com.pbwa.app.ui.screens.EventsScreen
import com.pbwa.app.ui.screens.FormResponsesScreen
import com.pbwa.app.ui.screens.HomeScreen
import com.pbwa.app.ui.screens.InAppDocumentReaderView
import com.pbwa.app.ui.screens.MembershipScreen
import com.pbwa.app.ui.screens.NoticesFormsScreen
import com.pbwa.app.ui.screens.SouvenirScreen

/**
 * Root composable wired strictly via MVI unidirectional data flow:
 * [PbwaStore.state] -> Screen -> [PbwaIntent] -> [PbwaStore.dispatch] -> [PbwaEffect].
 */
@Composable
fun App(
    store: PbwaStore = remember { PbwaStore() }
) {
    val state by store.state.collectAsState()
    PbwaTheme(language = state.language) {
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(store) {
            store.observeRepository()
        }

        LaunchedEffect(store) {
            store.effects.collect { effect ->
                when (effect) {
                    is PbwaEffect.ShowToast -> snackbarHostState.showSnackbar(effect.message)
                    is PbwaEffect.ShareText -> PlatformBridge.shareText(effect.title, effect.text)
                    is PbwaEffect.OpenWhatsApp -> PlatformBridge.openWhatsApp(effect.phoneDigits, effect.message)
                }
            }
        }

        val dispatch: (PbwaIntent) -> Unit = store::dispatch

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PbwaColors.IvoryCanvas)
        ) {
            val openDoc = state.activeDocument
            val openResponsesForm = state.activeResponsesFormId?.let { id ->
                state.snapshot.forms.firstOrNull { it.id == id }
            }
            val openScheduleEvent = state.activeScheduleEventId?.let { id ->
                state.snapshot.events.firstOrNull { it.id == id }
            }
            val openScheduleEditorEvent = state.activeScheduleEditorEventId?.let { id ->
                state.snapshot.events.firstOrNull { it.id == id }
            }

            // Keep the main navigation tree mounted underneath full-screen overlays
            // so selected sub-tabs, unsaved drafts, and scroll positions are always preserved.
            if (state.showAuthScreen) {
                AuthScreen(onIntent = dispatch)
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (state.isPreviewingAsMember && state.session.role == UserRole.ADMIN) {
                        Box(modifier = Modifier.statusBarsPadding()) {
                            AdminPreviewBanner(onExitPreview = { dispatch(PbwaIntent.TogglePreviewAsMember) })
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = state.activeTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() }
                        ) { tab ->
                            when (tab) {
                                AppTab.HOME -> HomeScreen(state, dispatch)
                                AppTab.EVENTS -> EventsScreen(state, dispatch)
                                AppTab.SOUVENIR -> SouvenirScreen(state, dispatch)
                                AppTab.NOTICES -> NoticesFormsScreen(state, dispatch)
                                AppTab.MEMBERSHIP -> MembershipScreen(state, dispatch)
                                AppTab.ADMIN_DASHBOARD -> AdminDashboardScreen(state, dispatch)
                                AppTab.ADMIN_MEMBERS -> AdminMembersScreen(state, dispatch)
                                AppTab.ADMIN_REMINDERS -> AdminRemindersScreen(state, dispatch)
                                AppTab.ADMIN_CONTENT -> AdminContentScreen(state, dispatch)
                            }
                        }

                        FloatingPbwaBottomBar(
                            isAdminMode = state.isAdminMode,
                            activeTab = state.activeTab,
                            unreadNoticeCount = state.unreadNoticeCount,
                            onSelect = { dispatch(PbwaIntent.Navigate(it)) },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }

            if (openScheduleEditorEvent != null) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PbwaColors.IvoryCanvas
                ) {
                    AdminScheduleEditorScreen(
                        event = openScheduleEditorEvent,
                        onBack = { dispatch(PbwaIntent.CloseScheduleEditor) },
                        onSave = { schedules ->
                            dispatch(PbwaIntent.UpdateEventSchedules(openScheduleEditorEvent.id, schedules))
                        }
                    )
                }
            }

            val draftScheduleEvent = state.draftScheduleEditorEvent
            if (draftScheduleEvent != null) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PbwaColors.IvoryCanvas
                ) {
                    AdminScheduleEditorScreen(
                        event = draftScheduleEvent,
                        onBack = { dispatch(PbwaIntent.CloseDraftScheduleEditor) },
                        onSave = { schedules ->
                            dispatch(PbwaIntent.SaveDraftEventSchedules(schedules))
                        }
                    )
                }
            }

            if (state.showContactSheet) {
                ContactUsBottomSheet(
                    defaultName = if (state.session.role == UserRole.GUEST) "" else state.session.displayName,
                    defaultPhone = state.linkedMember?.phone.orEmpty(),
                    onDismiss = { dispatch(PbwaIntent.CloseContactSheet) },
                    onSubmit = { name, phone, email, topic, message ->
                        dispatch(PbwaIntent.SubmitContactInquiry(name, phone, email, topic, message))
                    }
                )
            }

            if (openScheduleEvent != null) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PbwaColors.IvoryCanvas
                ) {
                    EventScheduleScreen(
                        event = openScheduleEvent,
                        onBack = { dispatch(PbwaIntent.CloseEventSchedule) }
                    )
                }
            }

            if (openResponsesForm != null) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PbwaColors.IvoryCanvas
                ) {
                    FormResponsesScreen(
                        form = openResponsesForm,
                        existingMembers = state.snapshot.members,
                        onApproveMember = { draft -> dispatch(PbwaIntent.OpenAddMemberSheet(draft)) },
                        onBack = { dispatch(PbwaIntent.CloseFormResponses) }
                    )
                }
            }

            state.addMemberDraft?.let { draft ->
                AddMemberBottomSheet(
                    draft = draft,
                    annualFeeInr = state.snapshot.homeConfig.annualFeeInr,
                    joiningFeeInr = state.snapshot.homeConfig.joiningFeeInr,
                    existingMembers = state.snapshot.members,
                    onDismiss = { dispatch(PbwaIntent.CloseAddMemberSheet) },
                    onCreate = { fullName, phone, email, ward, hh, isNew, paid, method, ref ->
                        dispatch(
                            PbwaIntent.AddMember(
                                fullName = fullName,
                                phone = phone,
                                email = email,
                                wardOrBlock = ward,
                                householdSize = hh,
                                isNewJoining = isNew,
                                markAsPaid = paid,
                                paymentMethod = method,
                                paymentRef = ref
                            )
                        )
                    }
                )
            }

            if (openDoc != null) {
                // Full-screen in-hierarchy reader (avoids iOS Dialog + UIKitView gesture interception)
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PbwaColors.IvoryCanvas
                ) {
                    InAppDocumentReaderView(
                        doc = openDoc,
                        onDismiss = { dispatch(PbwaIntent.CloseDocument) }
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (state.showAuthScreen) 20.dp else 94.dp, start = 16.dp, end = 16.dp)
            ) { data ->
                Snackbar(
                    shape = RoundedCornerShape(18.dp),
                    containerColor = PbwaColors.VelvetMaroon,
                    contentColor = PbwaColors.PureWhite
                ) {
                    Text(data.visuals.message, style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.PureWhite))
                }
            }
        }
    }
}
