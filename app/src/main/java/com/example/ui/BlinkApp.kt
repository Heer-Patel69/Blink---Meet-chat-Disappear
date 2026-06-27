package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.scale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.BlinkNode
import com.example.data.ChatMessage
import com.example.data.FriendConnection
import com.example.data.UserProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import androidx.compose.foundation.Canvas
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.isGranted
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.graphics.PathEffect

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlinkApp(viewModel: BlinkViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                // Creative Atmosphere: Background Radial Gradients to simulate liquid glass organic light leaks
                val brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE8DDFF), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = size.maxDimension * 0.7f
                )
                val tealBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF62FAE3).copy(alpha = 0.2f), Color.Transparent),
                    center = Offset(size.width, size.height * 0.7f),
                    radius = size.maxDimension * 0.6f
                )
                drawRect(brush = brush)
                drawRect(brush = tealBrush)
            }
            .background(LiquidBackground.copy(alpha = 0.8f))
    ) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                is Screen.Onboarding -> OnboardingScreen(viewModel)
                is Screen.Landing -> LandingScreen(viewModel)
                is Screen.Discovery -> DiscoveryScreen(viewModel)
                is Screen.Friends -> FriendsScreen(viewModel)
                is Screen.ManageConnections -> ManageConnectionsScreen(viewModel)
                is Screen.DiscoverNodes -> DiscoverNodesScreen(viewModel)
                is Screen.EphemeralProfile -> EphemeralProfileScreen(viewModel)
                is Screen.VoiceChat -> VoiceChatScreen(viewModel)
                is Screen.DesignCollectiveChat -> DesignCollectiveChatScreen(viewModel)
                is Screen.PrivateChatLuna -> PrivateChatLunaScreen(viewModel)
                is Screen.ScanCode -> ScanCodeScreen(viewModel)
            }
        }
    }
}

// Reusable Glassmorphic Container
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .border(1.dp, BorderGlass, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceGlass
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .then(
                    if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
                )
                .padding(20.dp)
        ) {
            content()
        }
    }
}

// Bottom navigation bar matching style specification
@Composable
fun BlinkBottomNavigation(
    activeScreen: Screen,
    onTabSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(72.dp)
            .border(1.dp, BorderGlass, RoundedCornerShape(99.dp)),
        shape = RoundedCornerShape(99.dp),
        color = SurfaceGlass,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                NavigationTab(Screen.Discovery, Icons.Default.Explore, "Discover"),
                NavigationTab(Screen.DiscoverNodes, Icons.Default.Hub, "Nodes"),
                NavigationTab(Screen.ManageConnections, Icons.Default.Forum, "Chats"),
                NavigationTab(Screen.EphemeralProfile, Icons.Default.Fingerprint, "Profile")
            )

            tabs.forEach { tab ->
                val isActive = activeScreen::class == tab.screen::class
                val backgroundAlpha by animateFloatAsState(if (isActive) 0.2f else 0.0f, label = "bgAlpha")

                Box(
                    modifier = Modifier
                        .testTag("tab_${tab.label.lowercase()}")
                        .clip(RoundedCornerShape(99.dp))
                        .background(PrimaryLavender.copy(alpha = backgroundAlpha))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(tab.screen) }
                        )
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isActive) PrimaryLavender else OnSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            color = if (isActive) PrimaryLavender else OnSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

data class NavigationTab(val screen: Screen, val icon: ImageVector, val label: String)

// ----------------------------------------------------
// 1. ONBOARDING SCREEN
// ----------------------------------------------------
@Composable
fun OnboardingScreen(viewModel: BlinkViewModel) {
    val context = LocalContext.current
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(30.dp))

        // Large aesthetic eye focal point
        Box(
            modifier = Modifier
                .size(260.dp)
                .border(2.dp, BorderGlass, CircleShape)
                .background(SurfaceGlass, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Simulated deep nebula eye reflections using gradients and vector assets
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFCEBDFF), Color(0xFF62FAE3))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BlurOn,
                    contentDescription = "Blink Nebula Eye",
                    tint = PrimaryLavender,
                    modifier = Modifier.size(90.dp)
                )
            }

            // Pulse-soft status indicator
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 12.dp)
                    .border(1.dp, BorderGlass, RoundedCornerShape(99.dp))
                    .background(SurfaceContainerLowest)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFF2DD4BF), CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "12,402 active frequencies",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurfaceVariant
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BlurOn,
                    contentDescription = null,
                    tint = PrimaryLavender,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "BLINK",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryLavender,
                    letterSpacing = (-0.02).sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Meet. Talk. Disappear.",
                fontSize = 20.sp,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Light,
                color = OnSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "An ephemeral social network where connections exist only in the moment. No archives. No logs. Just pure presence.",
                fontSize = 15.sp,
                color = OnSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp),
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Temporary Identity Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.03f)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, BorderGlass),
                modifier = Modifier.fillMaxWidth().testTag("temporary_identity_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TEMPORARY SESSION IDENTITY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryLavender,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, BorderGlass, RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = userProfile.avatarUrl,
                                contentDescription = "Temporary Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGrayText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = userProfile.username,
                                fontSize = 13.sp,
                                color = OnSurfaceVariant
                            )
                        }

                        // Re-roll button
                        IconButton(
                            onClick = {
                                viewModel.generateRandomIdentity()
                                Toast.makeText(context, "Identity re-rolled!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PrimaryLavender.copy(alpha = 0.1f))
                                .testTag("reroll_identity_onboarding")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Roll New Identity",
                                tint = PrimaryLavender
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your identity is generated automatically and vanishes completely when you leave.",
                        fontSize = 11.sp,
                        color = OnSurfaceVariant.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Button(
                onClick = { viewModel.navigateTo(Screen.Discovery) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryLavender),
                shape = RoundedCornerShape(99.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("get_started_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("GET STARTED", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(
                onClick = { viewModel.navigateTo(Screen.Landing) },
                modifier = Modifier.testTag("already_have_node_button")
            ) {
                Text(
                    text = "I already have a node / Learn More",
                    color = PrimaryLavender,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom privacy tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                PrivacyBadge(icon = Icons.Default.Lock, text = "Encrypted")
                Spacer(modifier = Modifier.width(8.dp))
                PrivacyBadge(icon = Icons.Default.TimerOff, text = "Zero-Logs")
                Spacer(modifier = Modifier.width(8.dp))
                PrivacyBadge(icon = Icons.Default.GroupAdd, text = "Invites Only")
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun PrivacyBadge(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .background(SecondaryContainer.copy(alpha = 0.2f), RoundedCornerShape(99.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SecondaryTeal,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = text, fontSize = 11.sp, color = SecondaryTeal, fontWeight = FontWeight.Bold)
    }
}

// ----------------------------------------------------
// 2. LANDING / SECURE INFO SCREEN
// ----------------------------------------------------
@Composable
fun LandingScreen(viewModel: BlinkViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Simple Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { viewModel.navigateBack() },
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryLavender)
            }
            Text(
                text = "SECURITY PROTOCOLS",
                fontWeight = FontWeight.Bold,
                color = PrimaryLavender,
                fontSize = 14.sp
            )
            IconButton(onClick = {}) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = PrimaryLavender)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pulse Badge
            Row(
                modifier = Modifier
                    .background(Color(0xFF2DD4BF).copy(alpha = 0.15f), RoundedCornerShape(99.dp))
                    .border(1.dp, Color(0xFF2DD4BF).copy(alpha = 0.3f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(Color(0xFF2DD4BF), CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Introducing Blink Protocol v2.0",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryTeal
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Meet. Talk. Disappear.",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PrimaryLavender,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Experience communication so secure it feels invisible. Built on zero-knowledge architecture with a liquid-glass aesthetic that brings serenity to absolute privacy.",
                fontSize = 16.sp,
                color = OnSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Abstract Glass Sphere graphic
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .border(1.dp, BorderGlass, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceGlass),
                contentAlignment = Alignment.Center
            ) {
                // Radial lights
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF62FAE3).copy(alpha = 0.3f), Color.Transparent),
                                    center = center,
                                    radius = size.minDimension * 0.4f
                                )
                            )
                        }
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        tint = PrimaryLavender,
                        modifier = Modifier.size(48.dp),
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Connection Secured", fontWeight = FontWeight.Bold, color = PrimaryLavender, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Silent Architecture",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkGrayText
            )
            Text(
                text = "Beneath the calm surface lies impenetrable cryptographic security.",
                fontSize = 14.sp,
                color = OnSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Encryption Grid cards
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SecurityFeatureCard(
                    icon = Icons.Default.EnhancedEncryption,
                    title = "End-to-End Encryption",
                    description = "Every message, call, and file is locked with keys that only you and the recipient hold. Not even we can see your data."
                )
                SecurityFeatureCard(
                    icon = Icons.Default.Fingerprint,
                    title = "Zero-Knowledge Proofs",
                    description = "We verify your identity without ever knowing who you are. True anonymity built into the protocol layer."
                )
                SecurityFeatureCard(
                    icon = Icons.Default.HourglassEmpty,
                    title = "Self-Destructing Media",
                    description = "Set timers on anything you send. Once viewed, the data dissolves from all devices and servers permanently."
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = { viewModel.navigateTo(Screen.Discovery) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryLavender),
                shape = RoundedCornerShape(99.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("GET STARTED FREE", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SecurityFeatureCard(icon: ImageVector, title: String, description: String) {
    GlassCard {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(PrimaryLavender.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = PrimaryLavender, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = description, color = OnSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}

// ----------------------------------------------------
// 3. DISCOVERY SCREEN (Dashboard)
// ----------------------------------------------------
@Composable
fun DiscoveryScreen(viewModel: BlinkViewModel) {
    val connections by viewModel.allConnections.collectAsStateWithLifecycle()
    val allNodes by viewModel.allNodes.collectAsStateWithLifecycle()
    val searchQuery by viewModel.discoverySearchQuery.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

    val activeConnections = connections.filter { !it.isPending && !it.isQuickAdd }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 90.dp) // Leave space for bottom bar
        ) {
            // Dashboard Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(Screen.VoiceChat) }) {
                    Icon(imageVector = Icons.Default.Shield, contentDescription = "Security", tint = PrimaryLavender, modifier = Modifier.size(28.dp))
                }
                Text(
                    text = "BLINK",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryLavender,
                    letterSpacing = (-0.02).sp
                )
                IconButton(onClick = { viewModel.navigateTo(Screen.EphemeralProfile) }) {
                    Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Profile", tint = PrimaryLavender, modifier = Modifier.size(28.dp))
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                // Large Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.discoverySearchQuery.value = it },
                    placeholder = { Text("Find friends, groups, or nodes...", color = OnSurfaceVariant.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = OnSurfaceVariant) },
                    trailingIcon = {
                        IconButton(
                            onClick = { viewModel.navigateTo(Screen.Friends) },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = PrimaryContainer),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Tune, contentDescription = "Tune", tint = OnPrimaryContainer, modifier = Modifier.size(18.dp))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .testTag("dashboard_search_input"),
                    shape = RoundedCornerShape(99.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceGlass,
                        unfocusedContainerColor = SurfaceGlass,
                        focusedBorderColor = PrimaryLavender,
                        unfocusedBorderColor = BorderGlass
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Active Now Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Active Now", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                    TextButton(onClick = { viewModel.navigateTo(Screen.Friends) }) {
                        Text(text = "See all", color = PrimaryLavender, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Horizontal list of active avatars
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(activeConnections) { connection ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable {
                                if (connection.name == "Sarah Jenkins") {
                                    viewModel.navigateTo(Screen.PrivateChatLuna)
                                }
                            }
                        ) {
                            Box(modifier = Modifier.size(64.dp)) {
                                if (connection.avatarUrl != null) {
                                    AsyncImage(
                                        model = connection.avatarUrl,
                                        contentDescription = connection.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .border(2.dp, SecondaryContainer, CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(PrimaryContainer, CircleShape)
                                            .border(2.dp, SecondaryContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = connection.name.take(1),
                                            fontWeight = FontWeight.Bold,
                                            color = OnPrimaryContainer,
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                                // Active Indicator Dot
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(Color(0xFF2DD4BF), CircleShape)
                                        .border(2.dp, Color.White, CircleShape)
                                        .align(Alignment.BottomEnd)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = connection.name.split(" ").first(), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = OnSurfaceVariant)
                        }
                    }

                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { viewModel.navigateTo(Screen.Friends) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .border(1.dp, BorderGlass, CircleShape)
                                    .background(SurfaceGlass, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Friend", tint = PrimaryLavender, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Add", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = OnSurfaceVariant)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Recent Groups Bento Section
                Text(text = "Recent Groups", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Design Sync card
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(170.dp),
                        onClick = { viewModel.navigateTo(Screen.DesignCollectiveChat) }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            // Overlapping avatars mockup
                            Row(modifier = Modifier.width(60.dp)) {
                                Box(modifier = Modifier.size(28.dp).background(Color(0xFFE8DDFF), CircleShape))
                                Box(modifier = Modifier.size(28.dp).offset(x = (-12).dp).background(Color(0xFF62FAE3), CircleShape))
                            }
                            Box(
                                modifier = Modifier
                                    .background(SecondaryContainer.copy(alpha = 0.2f), RoundedCornerShape(99.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = "4 New", fontSize = 10.sp, color = OnSecondaryContainer, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(text = "Design Sync", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkGrayText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Mia: Check out the new glassmorphic...", fontSize = 12.sp, color = OnSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    // Weekend Hike card
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(170.dp),
                        onClick = { viewModel.navigateTo(Screen.PrivateChatLuna) }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Row {
                                Box(modifier = Modifier.size(28.dp).background(Color(0xFFCEBDFF), CircleShape))
                                Box(modifier = Modifier.size(28.dp).offset(x = (-12).dp).background(Color(0xFFECE6F0), CircleShape))
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(text = "Weekend Hike", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = DarkGrayText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Alex: Are we still meeting...", fontSize = 12.sp, color = OnSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Suggested Nodes Side Card / Column
                Text(text = "Suggested Nodes", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                Spacer(modifier = Modifier.height(12.dp))

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    val context = LocalContext.current
                    val unjoinedNodes = allNodes.filter { !it.isJoined }
                    if (unjoinedNodes.isEmpty()) {
                        Text(text = "Joined all available nodes! Go check them out in the Nodes tab.", color = OnSurfaceVariant, fontSize = 13.sp)
                    } else {
                        unjoinedNodes.take(2).forEachIndexed { index, node ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(
                                                if (index == 0) PrimaryContainer.copy(alpha = 0.3f) else Color(0xFFF8E454).copy(alpha = 0.4f),
                                                RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (index == 0) Icons.Default.Palette else Icons.Default.Coffee,
                                            contentDescription = null,
                                            tint = if (index == 0) PrimaryLavender else Color(0xFF6A5F00)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = node.name, fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 14.sp)
                                        Text(text = "${node.membersCount} members", fontSize = 12.sp, color = OnSurfaceVariant)
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.toggleNodeJoined(node.id, true)
                                        Toast.makeText(context, "Joined ${node.name}!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.testTag("join_suggested_${node.id}")
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Join Node", tint = PrimaryLavender)
                                }
                            }
                            if (index < unjoinedNodes.take(2).size - 1) {
                                HorizontalDivider(color = BorderGlass.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // Bottom Navigation fixed overlay
        BlinkBottomNavigation(
            activeScreen = currentScreen,
            onTabSelected = { viewModel.navigateTo(it) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ----------------------------------------------------
// 4. FRIENDS & PENDING REQUESTS SCREEN
// ----------------------------------------------------
@Composable
fun FriendsScreen(viewModel: BlinkViewModel) {
    val connections by viewModel.allConnections.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val pendingRequests = connections.filter { it.isPending }
    val quickAddCandidates = connections.filter { it.isQuickAdd }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 90.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryLavender)
                }
                Text(
                    text = "ADD CONNECTIONS",
                    fontWeight = FontWeight.Bold,
                    color = PrimaryLavender,
                    fontSize = 14.sp
                )
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = PrimaryLavender)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                // Pending Requests Section
                Text(text = "Pending Requests", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                Spacer(modifier = Modifier.height(12.dp))

                if (pendingRequests.isEmpty()) {
                    Text(text = "No pending requests at the moment.", color = OnSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(vertical = 12.dp))
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        pendingRequests.forEach { req ->
                            GlassCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (req.avatarUrl != null) {
                                        AsyncImage(
                                            model = req.avatarUrl,
                                            contentDescription = req.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .background(PrimaryContainer, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = req.name.take(1), fontWeight = FontWeight.Bold, color = OnPrimaryContainer)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = req.name, fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 16.sp)
                                        Text(text = "${req.username} • ${req.timeAgo ?: "1h ago"}", fontSize = 13.sp, color = OnSurfaceVariant)
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Button(
                                        onClick = {
                                            viewModel.acceptRequest(req.id)
                                            Toast.makeText(context, "Added ${req.name}!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("accept_${req.id}")
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Accept", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.declineRequest(req.id)
                                            Toast.makeText(context, "Declined request", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .border(1.dp, BorderGlass, RoundedCornerShape(12.dp))
                                            .testTag("decline_${req.id}")
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = OnSurfaceVariant)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Decline", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OnSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Search by Code centerpiece card
                Text(text = "Add Friend", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                Spacer(modifier = Modifier.height(12.dp))

                var searchCodeInput by remember { mutableStateOf("") }
                GlassCard {
                    Text(text = "Search by Code", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Enter a unique Blink code to instantly connect with someone.", fontSize = 13.sp, color = OnSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = searchCodeInput,
                            onValueChange = { searchCodeInput = it },
                            placeholder = { Text("e.g. BLK-8X29", color = OnSurfaceVariant.copy(alpha = 0.5f)) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("blink_code_search_input"),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = SurfaceContainerLowest.copy(alpha = 0.5f),
                                unfocusedContainerColor = SurfaceContainerLowest.copy(alpha = 0.5f),
                                focusedBorderColor = PrimaryLavender,
                                unfocusedBorderColor = BorderGlass
                            ),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (searchCodeInput.isNotBlank()) {
                                    Toast.makeText(context, "Search for code: $searchCodeInput", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryLavender),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("blink_code_search_button"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // Quick Add Section
                Text(text = "Quick Add", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                Spacer(modifier = Modifier.height(12.dp))

                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        quickAddCandidates.forEachIndexed { idx, candidate ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(SurfaceContainerHigh, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = candidate.name.take(1), fontWeight = FontWeight.Bold, color = PrimaryLavender, fontSize = 16.sp)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(text = candidate.name, fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 14.sp)
                                        Text(text = candidate.relationshipInfo ?: "Contact", fontSize = 12.sp, color = OnSurfaceVariant)
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        viewModel.addQuickAddFriend(candidate)
                                        Toast.makeText(context, "Friend Added!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(SurfaceContainerHigh, CircleShape)
                                        .testTag("quick_add_${candidate.id}")
                                ) {
                                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add Friend", tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < quickAddCandidates.size - 1) {
                                HorizontalDivider(color = BorderGlass.copy(alpha = 0.3f))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        BlinkBottomNavigation(
            activeScreen = Screen.Discovery,
            onTabSelected = { viewModel.navigateTo(it) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ----------------------------------------------------
// 5. MANAGE CONNECTIONS (Active List) SCREEN
// ----------------------------------------------------
@Composable
fun ManageConnectionsScreen(viewModel: BlinkViewModel) {
    val connections by viewModel.allConnections.collectAsStateWithLifecycle()
    val searchQuery by viewModel.connectionsSearchQuery.collectAsStateWithLifecycle()
    val allNodes by viewModel.allNodes.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val activeConnections = connections.filter { !it.isPending && !it.isQuickAdd && (searchQuery.isBlank() || it.name.contains(searchQuery, true)) }
    val pendingCount = connections.count { it.isPending }

    var selectedTabIdx by remember { mutableStateOf(0) } // 0: Active, 1: Pending, 2: Nodes

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 90.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(Screen.VoiceChat) }) {
                    Icon(imageVector = Icons.Default.Security, contentDescription = "Security", tint = PrimaryLavender)
                }
                Text(
                    text = "BLINK",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryLavender
                )
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = PrimaryLavender)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Text(text = "Connections", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                Spacer(modifier = Modifier.height(12.dp))

                // Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.connectionsSearchQuery.value = it },
                    placeholder = { Text("Search friends by name or ID...", color = OnSurfaceVariant.copy(alpha = 0.5f)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = OnSurfaceVariant) },
                    trailingIcon = {
                        IconButton(onClick = { viewModel.navigateTo(Screen.ScanCode) }) {
                            Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = "Scan Code", tint = PrimaryLavender)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("connections_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceGlass,
                        unfocusedContainerColor = SurfaceGlass,
                        focusedBorderColor = PrimaryLavender,
                        unfocusedBorderColor = BorderGlass
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceContainerLow, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabLabels = listOf("Active", "Pending ($pendingCount)", "Nodes")
                    tabLabels.forEachIndexed { idx, label ->
                        val isSelected = selectedTabIdx == idx
                        val containerColor by animateColorAsState(if (isSelected) Color.White else Color.Transparent, label = "tabBg")
                        val textColor by animateColorAsState(if (isSelected) PrimaryLavender else OnSurfaceVariant, label = "tabText")

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(containerColor)
                                .clickable {
                                    selectedTabIdx = idx
                                    if (idx == 1) {
                                        viewModel.navigateTo(Screen.Friends)
                                    }
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = textColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Friends List
                if (selectedTabIdx == 0) {
                    if (activeConnections.isEmpty()) {
                        Text(text = "No active connections yet.", color = OnSurfaceVariant, modifier = Modifier.padding(vertical = 12.dp))
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            activeConnections.forEach { connection ->
                                var isToggled by remember { mutableStateOf(connection.status == "Pulse Active") }
                                GlassCard(
                                    onClick = {
                                        if (connection.name == "Sarah Jenkins") {
                                            viewModel.navigateTo(Screen.PrivateChatLuna)
                                        } else {
                                            viewModel.navigateTo(Screen.DesignCollectiveChat)
                                        }
                                    }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(48.dp)) {
                                                if (connection.avatarUrl != null) {
                                                    AsyncImage(
                                                        model = connection.avatarUrl,
                                                        contentDescription = connection.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .clip(CircleShape)
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(PrimaryContainer.copy(alpha = 0.3f), CircleShape),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(text = connection.name.take(1), fontWeight = FontWeight.Bold, color = PrimaryLavender)
                                                    }
                                                }
                                                // Small status ring
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .background(if (isToggled) Color(0xFF2DD4BF) else OnSurfaceVariant.copy(alpha = 0.4f), CircleShape)
                                                        .border(1.5.dp, Color.White, CircleShape)
                                                        .align(Alignment.BottomEnd)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Column {
                                                Text(text = connection.name, fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 15.sp)
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = if (isToggled) Icons.Default.CellTower else Icons.Default.VisibilityOff,
                                                        contentDescription = null,
                                                        tint = if (isToggled) SecondaryTeal else OnSurfaceVariant.copy(alpha = 0.6f),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = if (isToggled) "Pulse Active" else "Stealth Mode",
                                                        fontSize = 12.sp,
                                                        color = if (isToggled) SecondaryTeal else OnSurfaceVariant.copy(alpha = 0.6f)
                                                    )
                                                }
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Switch(
                                                checked = isToggled,
                                                onCheckedChange = { isToggled = it },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = PrimaryContainer,
                                                    uncheckedThumbColor = Color.White,
                                                    uncheckedTrackColor = SurfaceContainerHigh
                                                ),
                                                modifier = Modifier.scale(0.8f).testTag("toggle_friend_${connection.id}")
                                            )
                                            IconButton(onClick = {}) {
                                                Icon(imageVector = Icons.Default.MoreVert, contentDescription = "More Options", tint = OnSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Nodes list tab placeholder
                    val joinedNodes = allNodes.filter { it.isJoined }
                    if (joinedNodes.isEmpty()) {
                        Text(text = "You haven't joined any community nodes yet.", color = OnSurfaceVariant)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            joinedNodes.forEach { node ->
                                GlassCard(
                                    onClick = { viewModel.navigateTo(Screen.DiscoverNodes) }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(text = node.name, fontWeight = FontWeight.Bold, color = DarkGrayText)
                                        Icon(imageVector = Icons.Default.Hub, contentDescription = "Node", tint = PrimaryLavender)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Secure Code entering card
                GlassCard {
                    Text(text = "Add via Secure Code", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "Enter a 6-digit BLINK code to securely connect.", fontSize = 13.sp, color = OnSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))

                    var codeDigits = remember { mutableStateListOf("", "", "", "", "", "") }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0..5) {
                            OutlinedTextField(
                                value = codeDigits[i],
                                onValueChange = { input ->
                                    if (input.length <= 1) {
                                        codeDigits[i] = input
                                    }
                                },
                                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = PrimaryLavender),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("digit_input_$i"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceContainerLowest.copy(alpha = 0.5f),
                                    unfocusedContainerColor = SurfaceContainerLowest.copy(alpha = 0.5f),
                                    focusedBorderColor = PrimaryLavender,
                                    unfocusedBorderColor = BorderGlass
                                )
                            )
                            if (i == 2) {
                                Text(text = "-", color = OnSurfaceVariant, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val combined = codeDigits.joinToString("")
                            if (combined.length == 6) {
                                Toast.makeText(context, "Verifying code: $combined", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("scan_code_instead_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan Code Instead", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        BlinkBottomNavigation(
            activeScreen = currentScreen,
            onTabSelected = { viewModel.navigateTo(it) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ----------------------------------------------------
// 6. DISCOVER NODES SCREEN
// ----------------------------------------------------
@Composable
fun DiscoverNodesScreen(viewModel: BlinkViewModel) {
    val allNodes by viewModel.allNodes.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedNodeCategory.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val filteredNodes = allNodes.filter {
        selectedCategory == "All Nodes" || it.category.contains(selectedCategory, true)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 90.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.BlurOn, contentDescription = null, tint = PrimaryLavender, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "BLINK", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryLavender)
                }
                Row {
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = OnSurfaceVariant)
                    }
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.AccountCircle, contentDescription = "Account", tint = OnSurfaceVariant)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Text(text = "Discover Nodes", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = DarkGrayText, letterSpacing = (-0.01).sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Connect with vibrant communities across the decentralized web. Explore tech, culture, and private networks.", fontSize = 14.sp, color = OnSurfaceVariant, lineHeight = 20.sp)

                Spacer(modifier = Modifier.height(20.dp))

                // Categories horizontally scrollable row
                val categories = listOf("All Nodes", "Tech", "Music", "Privacy", "Art", "Gaming")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { category ->
                        val isSelected = selectedCategory == category
                        val bgColor by animateColorAsState(if (isSelected) PrimaryLavender else SurfaceContainerLow, label = "catBg")
                        val textColor by animateColorAsState(if (isSelected) Color.White else OnSurfaceVariant, label = "catText")

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(bgColor)
                                .clickable { viewModel.selectedNodeCategory.value = category }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                                .testTag("category_filter_$category")
                        ) {
                            Text(text = category, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = textColor)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Grid Bento for Node cards
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    filteredNodes.forEach { node ->
                        val isJoined = node.isJoined
                        GlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    if (node.isTrending) {
                                        Box(
                                            modifier = Modifier
                                                .background(SecondaryContainer, RoundedCornerShape(99.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(text = "Trending", fontSize = 10.sp, color = OnSecondaryContainer, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }

                                    Text(text = node.name, fontWeight = FontWeight.ExtraBold, color = DarkGrayText, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = node.description, fontSize = 13.sp, color = OnSurfaceVariant, lineHeight = 18.sp)
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .background(PrimaryContainer.copy(alpha = 0.15f), RoundedCornerShape(99.dp))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(text = node.category, fontSize = 11.sp, color = PrimaryLavender, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = node.membersCount, fontWeight = FontWeight.ExtraBold, color = PrimaryLavender, fontSize = 16.sp)
                                    Text(text = "members", fontSize = 11.sp, color = OnSurfaceVariant)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = {
                                            viewModel.toggleNodeJoined(node.id, !isJoined)
                                            val text = if (!isJoined) "Joined ${node.name}!" else "Left ${node.name}"
                                            Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isJoined) SurfaceContainerHigh else PrimaryLavender
                                        ),
                                        shape = RoundedCornerShape(99.dp),
                                        modifier = Modifier.testTag("node_action_${node.id}")
                                    ) {
                                        Text(
                                            text = if (isJoined) "Leave" else "Join",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isJoined) OnSurfaceVariant else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        BlinkBottomNavigation(
            activeScreen = currentScreen,
            onTabSelected = { viewModel.navigateTo(it) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ----------------------------------------------------
// 7. EPHEMERAL PROFILE SCREEN
// ----------------------------------------------------
@Composable
fun EphemeralProfileScreen(viewModel: BlinkViewModel) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val codeTimer by viewModel.blinkCodeTimer.collectAsStateWithLifecycle()
    val blinkCode by viewModel.currentBlinkCode.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showAvatarSelectionDialog by remember { mutableStateOf(false) }
    var customAvatarUrlInput by remember { mutableStateOf("") }

    if (showAvatarSelectionDialog) {
        AlertDialog(
            onDismissRequest = { showAvatarSelectionDialog = false },
            title = {
                Text(
                    text = "Customize Your Profile",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGrayText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Select from pre-designed avatars or input your own URL below. Changing your avatar unlocks a special badge!",
                        fontSize = 13.sp,
                        color = OnSurfaceVariant
                    )

                    Text(
                        text = "Pre-designed Avatars",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryLavender,
                        letterSpacing = 1.sp
                    )

                    val presetAvatars = listOf(
                        "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150",
                        "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=150",
                        "https://images.unsplash.com/photo-1614850523459-c2f4c699c52e?w=150",
                        "https://images.unsplash.com/photo-1618005198143-d3667c34b163?w=150",
                        "https://images.unsplash.com/photo-1541701494587-cb58502866ab?w=150",
                        "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?w=150"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            presetAvatars.take(3).forEach { url ->
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (userProfile.avatarUrl == url) 3.dp else 1.dp,
                                            color = if (userProfile.avatarUrl == url) PrimaryLavender else BorderGlass,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            viewModel.updateAvatar(url)
                                            Toast.makeText(context, "Avatar updated!", Toast.LENGTH_SHORT).show()
                                        }
                                ) {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = "Preset Avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            presetAvatars.drop(3).forEach { url ->
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (userProfile.avatarUrl == url) 3.dp else 1.dp,
                                            color = if (userProfile.avatarUrl == url) PrimaryLavender else BorderGlass,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            viewModel.updateAvatar(url)
                                            Toast.makeText(context, "Avatar updated!", Toast.LENGTH_SHORT).show()
                                        }
                                ) {
                                    AsyncImage(
                                        model = url,
                                        contentDescription = "Preset Avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Or Upload / Use Custom URL",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryLavender,
                        letterSpacing = 1.sp
                    )

                    OutlinedTextField(
                        value = customAvatarUrlInput,
                        onValueChange = { customAvatarUrlInput = it },
                        placeholder = { Text("Paste image link URL here...", fontSize = 12.sp, color = OnSurfaceVariant.copy(alpha = 0.5f)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_avatar_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryLavender,
                            unfocusedBorderColor = BorderGlass
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (customAvatarUrlInput.isNotBlank()) {
                            viewModel.updateAvatar(customAvatarUrlInput.trim())
                            Toast.makeText(context, "Custom avatar saved!", Toast.LENGTH_SHORT).show()
                            showAvatarSelectionDialog = false
                        } else {
                            showAvatarSelectionDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_avatar_btn")
                ) {
                    Text("SAVE", color = PrimaryLavender, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAvatarSelectionDialog = false }
                ) {
                    Text("CANCEL", color = OnSurfaceVariant)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 90.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.BlurOn, contentDescription = null, tint = PrimaryLavender, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "BLINK", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryLavender)
                }
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = OnSurfaceVariant)
                }
            }

            // User Photo & Name section
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(130.dp)) {
                    // Ethereal visual head placeholder or avatar
                    AsyncImage(
                        model = userProfile.avatarUrl,
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                    )
                    // Verified Badge
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(SecondaryContainer, CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                            .align(Alignment.BottomEnd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Verified, contentDescription = "Verified", tint = OnSecondaryContainer, modifier = Modifier.size(18.dp))
                    }
                    // Edit Profile / Edit Avatar Button
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(PrimaryLavender, CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                            .align(Alignment.BottomStart)
                            .clickable { showAvatarSelectionDialog = true }
                            .testTag("edit_avatar_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Avatar", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = userProfile.name, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DarkGrayText)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${userProfile.username} • Verified Node • Seattle Sector",
                    fontSize = 13.sp,
                    color = OnSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        viewModel.generateRandomIdentity()
                        Toast.makeText(context, "New identity generated!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryLavender.copy(alpha = 0.12f), contentColor = PrimaryLavender),
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier.testTag("reroll_identity_profile"),
                    elevation = null
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GENERATE RANDOM IDENTITY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Blink Code Card center representation
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                GlassCard {
                    Text(
                        text = "Your Blink Code",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryLavender,
                        letterSpacing = 2.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Dynamic Cryptographic Glyph
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        BlinkFrequencyGlyph(code = blinkCode)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 4 bold digits
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                    ) {
                        blinkCode.forEach { char ->
                            Box(
                                modifier = Modifier
                                    .size(54.dp, 64.dp)
                                    .background(Color.White, RoundedCornerShape(16.dp))
                                    .border(1.dp, BorderGlass, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = char.toString(),
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrimaryLavender
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "This code regenerates periodically. Countdown: $codeTimer\nShare it to allow temporary secure connections.",
                        fontSize = 12.sp,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                Toast.makeText(context, "Access Link Copied!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryLavender),
                            shape = RoundedCornerShape(99.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("share_temporary_access")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SHARE ACCESSIBILITY CODE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.navigateTo(Screen.ScanCode)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryTeal),
                            shape = RoundedCornerShape(99.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scan_another_code_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SCAN ANOTHER USER'S CODE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Invisible Mode Toggle
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(SecondaryContainer.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.VisibilityOff, contentDescription = null, tint = SecondaryTeal)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = "Invisible Mode", fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 16.sp)
                                Text(text = "Hide from local radar", fontSize = 12.sp, color = OnSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = userProfile.isInvisible,
                            onCheckedChange = { viewModel.toggleInvisibleMode(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryLavender,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = SurfaceContainerHigh
                            ),
                            modifier = Modifier.testTag("invisible_mode_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Auto-Vanish slider & checkboxes
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AutoDelete, contentDescription = null, tint = PrimaryLavender)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Auto-Vanish Protocols", fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Expiration Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Data Expiration", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnSurfaceVariant)
                            Text(text = "${userProfile.dataExpirationHours} Hours", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryLavender)
                        }
                        Slider(
                            value = userProfile.dataExpirationHours.toFloat(),
                            onValueChange = {
                                viewModel.saveAutoVanish(
                                    it.toInt(),
                                    userProfile.isSelfDestructEnabled,
                                    userProfile.isScreenshotLockdownEnabled
                                )
                            },
                            valueRange = 1f..72f,
                            colors = SliderDefaults.colors(
                                thumbColor = PrimaryLavender,
                                activeTrackColor = PrimaryLavender,
                                inactiveTrackColor = SurfaceContainerHigh
                            ),
                            modifier = Modifier.testTag("expiration_hours_slider")
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "1 HOUR", fontSize = 10.sp, color = OnSurfaceVariant.copy(alpha = 0.6f))
                            Text(text = "72 HOURS", fontSize = 10.sp, color = OnSurfaceVariant.copy(alpha = 0.6f))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderGlass.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Chat Self-Destruct
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Self-Destruct Chats", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                            Text(text = "Wipe thread after reading", fontSize = 12.sp, color = OnSurfaceVariant)
                        }
                        Switch(
                            checked = userProfile.isSelfDestructEnabled,
                            onCheckedChange = {
                                viewModel.saveAutoVanish(
                                    userProfile.dataExpirationHours,
                                    it,
                                    userProfile.isScreenshotLockdownEnabled
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryLavender,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = SurfaceContainerHigh
                            ),
                            modifier = Modifier.testTag("self_destruct_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderGlass.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Screenshot Lockdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "Screenshot Lockdown", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkGrayText)
                            Text(text = "Notify & block captures", fontSize = 12.sp, color = OnSurfaceVariant)
                        }
                        Switch(
                            checked = userProfile.isScreenshotLockdownEnabled,
                            onCheckedChange = {
                                viewModel.saveAutoVanish(
                                    userProfile.dataExpirationHours,
                                    userProfile.isSelfDestructEnabled,
                                    it
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = PrimaryLavender,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = SurfaceContainerHigh
                            ),
                            modifier = Modifier.testTag("screenshot_lockdown_switch")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Privacy Core Status Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SecondaryContainer.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        .border(1.dp, SecondaryContainer.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = SecondaryTeal)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "Privacy Core Active", fontWeight = FontWeight.Bold, color = OnSecondaryContainer, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your data is currently encrypted with end-to-end ephemeral keys. No traces remain after the 24h window.",
                            fontSize = 12.sp,
                            color = OnSecondaryContainer.copy(alpha = 0.8f),
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Badges & Achievements Section
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.MilitaryTech, contentDescription = null, tint = PrimaryLavender, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Unlocked Badges", fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 16.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val allBadges = listOf(
                        Triple("Privacy Pioneer", "Default beginner badge", Icons.Default.VerifiedUser),
                        Triple("Stealth Operator", "Activated invisible mode", Icons.Default.VisibilityOff),
                        Triple("Vanish Master", "Configured auto-vanish settings", Icons.Default.AutoDelete),
                        Triple("Node Pioneer", "Joined a community node", Icons.Default.Language),
                        Triple("Frequency Wave", "Joined voice frequency chat", Icons.Default.RecordVoiceOver),
                        Triple("Blink Explorer", "Connected via Blink Code scan", Icons.Default.Explore),
                        Triple("Stylist", "Updated your profile avatar", Icons.Default.Brush)
                    )

                    val unlockedList = userProfile.unlockedBadges.split(",").map { it.trim() }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        allBadges.forEach { (name, desc, icon) ->
                            val isUnlocked = unlockedList.contains(name) || name == "Privacy Pioneer" // Ensure fallback
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isUnlocked) PrimaryLavender.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.03f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isUnlocked) PrimaryLavender.copy(alpha = 0.2f) else BorderGlass.copy(alpha = 0.1f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (isUnlocked) PrimaryLavender.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.1f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = name,
                                        tint = if (isUnlocked) PrimaryLavender else Color.Gray.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = name,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUnlocked) DarkGrayText else Color.Gray.copy(alpha = 0.7f),
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = desc,
                                        color = if (isUnlocked) OnSurfaceVariant else Color.Gray.copy(alpha = 0.5f),
                                        fontSize = 11.sp
                                    )
                                }
                                if (isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Unlocked",
                                        tint = SecondaryTeal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = Color.Gray.copy(alpha = 0.4f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        BlinkBottomNavigation(
            activeScreen = currentScreen,
            onTabSelected = { viewModel.navigateTo(it) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ----------------------------------------------------
// 8. VOICE CHAT / WALKIE TALKIE SCREEN
// ----------------------------------------------------
@Composable
fun VoiceChatScreen(viewModel: BlinkViewModel) {
    val isJoined by viewModel.isVoiceFreqJoined.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 90.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryLavender)
                }
                Text(
                    text = "BLINK",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryLavender
                )
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = PrimaryLavender)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Central large pulsing walkie talkie button
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .drawBehind {
                            // Infinite visual ripples mock
                            if (isJoined) {
                                drawCircle(
                                    color = PrimaryLavender.copy(alpha = 0.1f),
                                    radius = size.minDimension * 0.9f
                                )
                                drawCircle(
                                    color = PrimaryLavender.copy(alpha = 0.05f),
                                    radius = size.minDimension * 1.2f
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val containerColor by animateColorAsState(if (isJoined) SecondaryContainer else PrimaryLavender, label = "micBg")
                    val iconColor by animateColorAsState(if (isJoined) OnSecondaryContainer else Color.White, label = "micTint")

                    Button(
                        onClick = { viewModel.toggleVoiceFreqJoin() },
                        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(150.dp)
                            .border(4.dp, Color.White, CircleShape)
                            .testTag("join_freq_central_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = "Voice Call",
                                tint = iconColor,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isJoined) "ACTIVE" else "JOIN FREQ",
                                fontWeight = FontWeight.Bold,
                                color = iconColor,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Active Nodes List
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(text = "ACTIVE NODES", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = OnSurfaceVariant, letterSpacing = 2.sp)

                    // Design Collective Voice Active Node
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(SecondaryContainer.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.GraphicEq, contentDescription = null, tint = SecondaryTeal)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(text = "Design Collective", fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 16.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(6.dp).background(Color(0xFF2DD4BF), CircleShape))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Live Sync", fontSize = 12.sp, color = SecondaryTeal)
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "12", fontWeight = FontWeight.Bold, color = PrimaryLavender, fontSize = 16.sp)
                                Text(text = "online", fontSize = 11.sp, color = OnSurfaceVariant)
                            }
                        }
                    }

                    // Global Ops Idle Node
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(PrimaryContainer.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.Public, contentDescription = null, tint = PrimaryLavender)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(text = "Global Ops", fontWeight = FontWeight.Bold, color = DarkGrayText, fontSize = 16.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(6.dp).background(OnSurfaceVariant.copy(alpha = 0.4f), CircleShape))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = "Idle", fontSize = 12.sp, color = OnSurfaceVariant)
                                    }
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "4", fontWeight = FontWeight.Bold, color = OnSurfaceVariant, fontSize = 16.sp)
                                Text(text = "online", fontSize = 11.sp, color = OnSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Quick Controls Floating Panel at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp)
                .border(1.dp, BorderGlass, RoundedCornerShape(99.dp))
                .background(SurfaceGlass)
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Volume", tint = OnSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(PrimaryContainer, CircleShape)
                        .clip(CircleShape)
                        .clickable { viewModel.toggleMute() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute",
                        tint = OnPrimaryContainer
                    )
                }
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.LockClock, contentDescription = "Lock", tint = OnSurfaceVariant)
                }
            }
        }

        BlinkBottomNavigation(
            activeScreen = currentScreen,
            onTabSelected = { viewModel.navigateTo(it) },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ----------------------------------------------------
// 9. DESIGN COLLECTIVE GROUP CHAT SCREEN
// ----------------------------------------------------
@Composable
fun DesignCollectiveChatScreen(viewModel: BlinkViewModel) {
    val messages by viewModel.designCollectiveMessages.collectAsStateWithLifecycle()
    var currentInputText by remember { mutableStateOf("") }
    var selfDestructDurationSec by remember { mutableStateOf<Int?>(null) } // null = standard, 60 = Whisper, 300 = 5m
    val listState = rememberLazyListState()

    // Scroll to bottom when new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Group Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceGlass)
                .border(1.dp, BorderGlass)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryLavender)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "Design Collective", fontWeight = FontWeight.Bold, color = PrimaryLavender, fontSize = 18.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Shield, contentDescription = "Secure", tint = SecondaryTeal, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "E2E Encrypted", color = SecondaryTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            IconButton(onClick = {}) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings", tint = PrimaryLavender)
            }
        }

        // Chat Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(SurfaceGlass, RoundedCornerShape(99.dp))
                            .border(1.dp, BorderGlass, RoundedCornerShape(99.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Today", fontSize = 12.sp, color = OnSurfaceVariant, fontWeight = FontWeight.Medium)
                    }
                }
            }

            items(messages) { message ->
                MessageBubble(message = message)
            }

            item {
                // Typing Indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.5f), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Row(
                        modifier = Modifier
                            .background(SurfaceGlass, RoundedCornerShape(24.dp))
                            .border(1.dp, BorderGlass, RoundedCornerShape(24.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        BouncingDots()
                    }
                }
            }
        }

        // Floating Whisper Input Area at bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Whisper self-destruct mode toggler banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .background(
                        if (selfDestructDurationSec != null) PrimaryLavender.copy(alpha = 0.1f) else Color.Transparent,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = if (selfDestructDurationSec != null) PrimaryLavender else OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (selfDestructDurationSec) {
                            60 -> "Whisper Mode (60s countdown)"
                            300 -> "5-Min Vanish (300s countdown)"
                            else -> "Standard Whisper"
                        },
                        fontSize = 12.sp,
                        color = if (selfDestructDurationSec != null) PrimaryLavender else OnSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        null to "Standard",
                        60 to "60s",
                        300 to "5m"
                    ).forEach { (duration, label) ->
                        val isSelected = selfDestructDurationSec == duration
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (isSelected) PrimaryLavender else Color.Transparent)
                                .clickable { selfDestructDurationSec = duration }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("group_expiry_option_${label.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else OnSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderGlass, RoundedCornerShape(99.dp))
                    .background(SurfaceGlass)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Attachment", tint = OnSurfaceVariant)
                }

                OutlinedTextField(
                    value = currentInputText,
                    onValueChange = { currentInputText = it },
                    placeholder = { Text("Whisper...", color = OnSurfaceVariant.copy(alpha = 0.5f)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("group_whisper_input"),
                    shape = RoundedCornerShape(99.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true
                )

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(PrimaryLavender, CircleShape)
                        .clip(CircleShape)
                        .clickable {
                            if (currentInputText.isNotBlank()) {
                                viewModel.sendMessage(
                                    chatId = "group_design",
                                    text = currentInputText,
                                    customSelfDestructSec = selfDestructDurationSec
                                )
                                currentInputText = ""
                            }
                        }
                        .testTag("group_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Mic, contentDescription = "Send/Voice", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

// Bouncing dots typing indicator simulation
@Composable
fun BouncingDots() {
    val infiniteTransition = rememberInfiniteTransition(label = "dots")
    val alpha1 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(animation = tween(500, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "alpha1"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(6.dp).background(OnSurfaceVariant.copy(alpha = alpha1), CircleShape))
        Box(modifier = Modifier.size(6.dp).background(OnSurfaceVariant.copy(alpha = alpha1), CircleShape))
        Box(modifier = Modifier.size(6.dp).background(OnSurfaceVariant.copy(alpha = alpha1), CircleShape))
    }
}

// ----------------------------------------------------
// 10. LUNA PRIVATE CHAT SCREEN (WITH ACTIVE SELF-DESTRUCTS)
// ----------------------------------------------------
@Composable
fun PrivateChatLunaScreen(viewModel: BlinkViewModel) {
    val messages by viewModel.lunaMessages.collectAsStateWithLifecycle()
    var currentInputText by remember { mutableStateOf("") }
    var selfDestructDurationSec by remember { mutableStateOf<Int?>(null) } // null = standard, 60 = Whisper, 300 = 5m
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceGlass)
                .border(1.dp, BorderGlass)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryLavender)
                }
                Spacer(modifier = Modifier.width(4.dp))
                AsyncImage(
                    model = "https://lh3.googleusercontent.com/aida-public/AB6AXuBtWrfn0JT8Bps7ePgEhM3ULsltVg3Mf_eNfF9US0KV4TDKfbY0MGgjqf6siOFeoICfypSJYlhGu8uXLTZi0IVvUBNxYcuj56FhDh0d2nFzwAHSTb-DFdZ0W0LU2bP0ADUG5KhytiHQjkj_RtZh76YwU1BEDmcGjpmgCuKc-gPdNej-j2yMeNoa5MDUH6H1Wb-cdokdVzhKOyT3cDNu8VLN53SlZBOrwzvIKyBMB0yi1SGIoaVqimUxBI_wc2Mnil1zQtoornDbH2g",
                    contentDescription = "Luna",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, PrimaryContainer, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Luna", fontWeight = FontWeight.Bold, color = PrimaryLavender, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(Color(0xFF2DD4BF), CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Active Node", color = OnSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row {
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.Videocam, contentDescription = "Video Call", tint = OnSurfaceVariant)
                }
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = "Info", tint = OnSurfaceVariant)
                }
            }
        }

        // Chat Body
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(SurfaceGlass, RoundedCornerShape(99.dp))
                            .border(1.dp, BorderGlass, RoundedCornerShape(99.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = PrimaryLavender, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Whisper encryption active", fontSize = 12.sp, color = OnSurfaceVariant, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            items(messages) { message ->
                MessageBubble(message = message)
            }
        }

        // Bottom Input slot and Whisper toggle
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            // Whisper self-destruct mode toggler banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .background(
                        if (selfDestructDurationSec != null) PrimaryLavender.copy(alpha = 0.1f) else Color.Transparent,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = if (selfDestructDurationSec != null) PrimaryLavender else OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (selfDestructDurationSec) {
                            60 -> "Whisper Mode (60s countdown)"
                            300 -> "5-Min Vanish (300s countdown)"
                            else -> "Standard Whisper"
                        },
                        fontSize = 12.sp,
                        color = if (selfDestructDurationSec != null) PrimaryLavender else OnSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        null to "Standard",
                        60 to "60s",
                        300 to "5m"
                    ).forEach { (duration, label) ->
                        val isSelected = selfDestructDurationSec == duration
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (isSelected) PrimaryLavender else Color.Transparent)
                                .clickable { selfDestructDurationSec = duration }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("private_expiry_option_${label.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else OnSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderGlass, RoundedCornerShape(99.dp))
                    .background(SurfaceGlass)
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {}) {
                    Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Add", tint = PrimaryLavender)
                }

                OutlinedTextField(
                    value = currentInputText,
                    onValueChange = { currentInputText = it },
                    placeholder = { Text("Whisper your thoughts...", color = OnSurfaceVariant.copy(alpha = 0.4f)) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("private_whisper_input"),
                    shape = RoundedCornerShape(99.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.Mood, contentDescription = "Emoji", tint = OnSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(PrimaryLavender, CircleShape)
                            .clip(CircleShape)
                            .clickable {
                                if (currentInputText.isNotBlank()) {
                                    viewModel.sendMessage(
                                        chatId = "private_luna",
                                        text = currentInputText,
                                        customSelfDestructSec = selfDestructDurationSec
                                    )
                                    currentInputText = ""
                                }
                            }
                            .testTag("private_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

// Beautiful message bubbles mapping exactly to Spec
@Composable
fun MessageBubble(message: ChatMessage) {
    val alignment = if (message.isSentByMe) Alignment.End else Alignment.Start
    val bubbleColor = if (message.isSentByMe) PrimaryContainer.copy(alpha = 0.25f) else Color.White
    val bubbleShape = if (message.isSentByMe) {
        RoundedCornerShape(24.dp, 24.dp, 4.dp, 24.dp)
    } else {
        RoundedCornerShape(24.dp, 24.dp, 24.dp, 4.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = alignment
    ) {
        if (!message.isSentByMe) {
            Text(
                text = message.senderName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (message.isSentByMe) Arrangement.End else Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (!message.isSentByMe && message.senderAvatarUrl != null) {
                AsyncImage(
                    model = message.senderAvatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .align(Alignment.Bottom)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier
                    .background(bubbleColor, bubbleShape)
                    .border(1.dp, BorderGlass, bubbleShape)
                    .padding(14.dp)
                    .widthIn(max = 260.dp)
            ) {
                if (message.imageUrl != null) {
                    AsyncImage(
                        model = message.imageUrl,
                        contentDescription = "Image attachment",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = message.messageText,
                    fontSize = 14.sp,
                    color = DarkGrayText,
                    fontStyle = if (message.selfDestructSeconds != null) FontStyle.Italic else FontStyle.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Time or Countdown Left indicator
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            if (message.timeLeftSeconds != null) {
                Row(
                    modifier = Modifier
                        .background(PrimaryLavender.copy(alpha = 0.1f), RoundedCornerShape(99.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Timer, contentDescription = null, tint = PrimaryLavender, modifier = Modifier.size(10.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    val mins = message.timeLeftSeconds / 60
                    val secs = message.timeLeftSeconds % 60
                    Text(
                        text = String.format("%d:%02d", mins, secs),
                        fontSize = 10.sp,
                        color = PrimaryLavender,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(text = "10:45 AM", fontSize = 10.sp, color = OnSurfaceVariant.copy(alpha = 0.5f))
                if (message.isSentByMe) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.Default.DoneAll, contentDescription = "Sent", tint = PrimaryLavender, modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}

@Composable
fun BlinkFrequencyGlyph(code: String, modifier: Modifier = Modifier) {
    val digits = code.map { it.toString().toIntOrNull() ?: 0 }
    val ringCount = if (digits.isNotEmpty()) (digits[0] % 4) + 2 else 3
    val spokeCount = if (digits.size > 1) (digits[1] % 6) + 4 else 8
    val colorIndex = if (digits.size > 2) digits[2] % 4 else 0
    val dotCount = if (digits.size > 3) (digits[3] % 5) + 3 else 5

    val glyphColor = when (colorIndex) {
        0 -> PrimaryLavender
        1 -> SecondaryTeal
        2 -> Color(0xFFFF4081)
        else -> Color(0xFF00E676)
    }

    Box(
        modifier = modifier
            .size(160.dp)
            .background(Color.Black.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            .border(1.dp, BorderGlass, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(130.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = size.width / 2f

            for (i in 1..ringCount) {
                val radius = maxRadius * (i.toFloat() / ringCount.toFloat())
                drawCircle(
                    color = glyphColor.copy(alpha = 0.15f * i),
                    radius = radius,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(10f, 10f),
                            0f
                        )
                    )
                )
            }

            for (i in 0 until spokeCount) {
                val angle = (2 * Math.PI * i) / spokeCount
                val start = Offset(
                    center.x + (maxRadius * 0.2f * Math.cos(angle)).toFloat(),
                    center.y + (maxRadius * 0.2f * Math.sin(angle)).toFloat()
                )
                val end = Offset(
                    center.x + (maxRadius * 0.95f * Math.cos(angle)).toFloat(),
                    center.y + (maxRadius * 0.95f * Math.sin(angle)).toFloat()
                )
                drawLine(
                    color = glyphColor.copy(alpha = 0.35f),
                    start = start,
                    end = end,
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            for (i in 0 until dotCount) {
                val angle = (2 * Math.PI * i) / dotCount + (Math.PI / dotCount)
                val dotRadius = 6.dp.toPx()
                val orbitRadius = maxRadius * 0.75f
                val dotCenter = Offset(
                    center.x + (orbitRadius * Math.cos(angle)).toFloat(),
                    center.y + (orbitRadius * Math.sin(angle)).toFloat()
                )
                drawCircle(
                    color = glyphColor,
                    radius = dotRadius,
                    center = dotCenter
                )
                drawCircle(
                    color = Color.White,
                    radius = dotRadius * 0.4f,
                    center = dotCenter
                )
            }

            drawCircle(
                color = glyphColor,
                radius = 12.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color.White,
                radius = 5.dp.toPx(),
                center = center
            )
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanCodeScreen(viewModel: BlinkViewModel) {
    val context = LocalContext.current
    var manualCodeInput by remember { mutableStateOf("") }
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    val infiniteTransition = rememberInfiniteTransition(label = "laser")
    val laserYOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 240f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laserY"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.navigateTo(Screen.EphemeralProfile) },
                modifier = Modifier.testTag("scan_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = PrimaryLavender
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Connect via Blink Code",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGrayText
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Scan a user's Dynamic Frequency Glyph or type their 4-digit code to securely link without a phone number.",
                fontSize = 13.sp,
                color = OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Box(
                modifier = Modifier
                    .size(280.dp)
                    .background(Color.Black, RoundedCornerShape(24.dp))
                    .border(2.dp, PrimaryLavender, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (cameraPermissionState.status.isGranted) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                try {
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        ctx as androidx.lifecycle.LifecycleOwner,
                                        cameraSelector,
                                        preview
                                    )
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }, androidx.core.content.ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 3.dp.toPx()
                            val len = 20.dp.toPx()
                            val w = size.width
                            val h = size.height

                            drawLine(PrimaryLavender, Offset(0f, 0f), Offset(len, 0f), strokeWidth)
                            drawLine(PrimaryLavender, Offset(0f, 0f), Offset(0f, len), strokeWidth)

                            drawLine(PrimaryLavender, Offset(w, 0f), Offset(w - len, 0f), strokeWidth)
                            drawLine(PrimaryLavender, Offset(w, 0f), Offset(w, len), strokeWidth)

                            drawLine(PrimaryLavender, Offset(0f, h), Offset(len, h), strokeWidth)
                            drawLine(PrimaryLavender, Offset(0f, h), Offset(0f, h - len), strokeWidth)

                            drawLine(PrimaryLavender, Offset(w, h), Offset(w - len, h), strokeWidth)
                            drawLine(PrimaryLavender, Offset(w, h), Offset(w, h - len), strokeWidth)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .offset(y = laserYOffset.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            SecondaryTeal,
                                            Color.White,
                                            SecondaryTeal,
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }

                    LaunchedEffect(Unit) {
                        delay(2500)
                        val mockCode = listOf("3482", "5819", "2941").random()
                        viewModel.scanBlinkCode(mockCode) { success, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            if (success) {
                                viewModel.navigateTo(Screen.EphemeralProfile)
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Camera access is required to scan Glyphs",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { cameraPermissionState.launchPermissionRequest() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryLavender),
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text("Enable Camera", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Manual Digital Entry",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGrayText
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = manualCodeInput,
                        onValueChange = {
                            if (it.length <= 4 && it.all { c -> c.isDigit() }) {
                                manualCodeInput = it
                            }
                        },
                        placeholder = { Text("Enter 4-digit Blink Code...", color = OnSurfaceVariant.copy(alpha = 0.5f), fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manual_code_input_field"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryLavender,
                            unfocusedBorderColor = BorderGlass
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Button(
                        onClick = {
                            viewModel.scanBlinkCode(manualCodeInput) { success, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                if (success) {
                                    viewModel.navigateTo(Screen.EphemeralProfile)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryLavender),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("manual_code_connect_btn"),
                        enabled = manualCodeInput.length == 4
                    ) {
                        Text("Connect", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

