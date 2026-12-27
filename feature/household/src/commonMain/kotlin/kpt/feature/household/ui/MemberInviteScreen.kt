/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.household.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch
import kpt.core.base.designsystem.component.HeroCard
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.base.ui.util.ShareUtils
import kpt.core.designsystem.theme.spacing
import kpt.core.model.household.HouseholdMember
import kpt.core.model.household.MemberRole
import kpt.feature.household.generated.resources.Res
import kpt.feature.household.generated.resources.screens_household_invite_add_member
import kpt.feature.household.generated.resources.screens_household_invite_code_label
import kpt.feature.household.generated.resources.screens_household_invite_howto
import kpt.feature.household.generated.resources.screens_household_invite_new_member
import kpt.feature.household.generated.resources.screens_household_invite_share
import kpt.feature.household.generated.resources.screens_household_invite_share_message
import kpt.feature.household.generated.resources.screens_household_member_invite_back_cd
import kpt.feature.household.generated.resources.screens_household_member_invite_title
import kpt.feature.household.generated.resources.screens_household_members_list_title
import kpt.feature.household.generated.resources.screens_household_role_member
import kpt.feature.household.generated.resources.screens_household_role_owner
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Invite a member: a large invite code with Share (platform share sheet), a short how-to, and the
 * member list. "Add a member" simulates a join on this single device. Built to the Stitch
 * `member-invite` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberInviteScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MemberInviteViewModel = koinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier.testTag(TestTags.MemberInvite.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_household_member_invite_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_household_member_invite_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.home,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { home, _ ->
            val code = home.household?.inviteCode.orEmpty()
            val shareMessage = stringResource(Res.string.screens_household_invite_share_message, code)
            val newMemberName = stringResource(Res.string.screens_household_invite_new_member, home.members.size + 1)
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg),
                contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                verticalArrangement = Arrangement.spacedBy(sp.md),
            ) {
                item(key = "code") {
                    InviteCodeHero(
                        code = code,
                        onShare = { scope.launch { ShareUtils.shareText(shareMessage) } },
                    )
                }
                item(key = "howto") {
                    Text(
                        text = stringResource(Res.string.screens_household_invite_howto),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item(key = "add") {
                    OutlinedButton(
                        onClick = { viewModel.addMember(newMemberName) },
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.MemberInvite.ADD_MEMBER),
                    ) {
                        Text(stringResource(Res.string.screens_household_invite_add_member))
                    }
                }
                item(key = "members_header") {
                    Text(
                        text = stringResource(Res.string.screens_household_members_list_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                items(items = home.members, key = { it.id }) { member -> MemberRow(member = member) }
            }
        }
    }
}

@Composable
private fun InviteCodeHero(code: String, onShare: () -> Unit) {
    val sp = MaterialTheme.spacing
    HeroCard(modifier = Modifier.testTag(TestTags.MemberInvite.CODE)) {
        Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.screens_household_invite_code_label),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = code,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            )
            TextButton(onClick = onShare) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Text(
                    text = stringResource(Res.string.screens_household_invite_share),
                    modifier = Modifier.padding(start = sp.sm),
                )
            }
        }
    }
}

@Composable
private fun MemberRow(member: HouseholdMember) {
    val roleLabel = when (member.role) {
        MemberRole.OWNER -> stringResource(Res.string.screens_household_role_owner)
        MemberRole.MEMBER -> stringResource(Res.string.screens_household_role_member)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = member.name, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = roleLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
