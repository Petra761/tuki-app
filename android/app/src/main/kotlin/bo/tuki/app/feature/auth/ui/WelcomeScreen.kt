package bo.tuki.app.feature.auth.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bo.tuki.app.R
import bo.tuki.app.core.designsystem.TukiTheme
import kotlinx.serialization.Serializable

// Ruta de la pantalla de bienvenida (sin sesión).
@Serializable
data object WelcomeRoute

// Primera pantalla sin sesión, fiel al prototipo bienvenida.html.
@Composable
fun WelcomeScreen(onContinueWithEmail: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    var notice by rememberSaveable { mutableStateOf("") }
    val googleLabel = stringResource(R.string.auth_provider_google)
    val githubLabel = stringResource(R.string.auth_provider_github)
    val googleNotice = stringResource(R.string.auth_provider_notice, googleLabel)
    val githubNotice = stringResource(R.string.auth_provider_notice, githubLabel)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(26.dp))

        // Logo y nombre de la app.
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(R.drawable.tuki_logo_color),
                contentDescription = null,
                modifier = Modifier.size(width = 40.dp, height = 39.dp),
            )
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = colors.text,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Abanico decorativo con las formas de las tarjetas de cuenta.
        AccountCardsFan(
            modifier = Modifier
                .fillMaxWidth()
                .height(236.dp)
                .clearAndSetSemantics {},
        )

        Text(
            text = stringResource(R.string.welcome_title),
            modifier = Modifier.semantics { heading() },
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
            textAlign = TextAlign.Center,
            color = colors.text,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.welcome_subtitle),
            fontSize = 14.sp,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            color = colors.textSecondary,
        )

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AuthProviderButton(
                text = stringResource(R.string.auth_continue_google),
                iconRes = R.drawable.ic_brand_google,
                emphasized = true,
                onClick = { notice = googleNotice },
            )
            AuthProviderButton(
                text = stringResource(R.string.auth_continue_github),
                iconRes = R.drawable.ic_brand_github,
                onClick = { notice = githubNotice },
            )
            AuthTextActionButton(
                text = stringResource(R.string.auth_continue_email),
                iconRes = R.drawable.ic_mail,
                onClick = onContinueWithEmail,
            )
            Text(
                text = notice,
                modifier = Modifier.heightIn(min = 18.dp),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
private fun AccountCardsFan(modifier: Modifier = Modifier) {
    val colors = TukiTheme.colors
    val isDark = colors.background.luminance() < 0.5f
    // Mismos roles que tarjetas.css en tema claro y oscuro.
    val debitBg = if (isDark) colors.bottomBar else colors.segmentTrack
    val phoneFrame = if (isDark) colors.segmentThumb else colors.track
    val stitchColor = colors.textSecondary.copy(alpha = if (isDark) 0.55f else 0.45f)

    Box(modifier = modifier) {
        // Círculo destacado detrás de las tres tarjetas.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 14.dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(colors.highlight),
        )

        // Efectivo: billetera con costuras y correa con broche.
        CashFanCard(
            name = stringResource(R.string.welcome_card_cash),
            amount = stringResource(R.string.welcome_card_cash_amount),
            background = colors.highlight,
            stitchColor = stitchColor,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 4.dp, y = 40.dp)
                .width(142.dp)
                .graphicsLayer { rotationZ = -9f },
        )

        // Billetera digital: forma de celular con QR.
        WalletFanCard(
            name = stringResource(R.string.welcome_card_wallet),
            amount = stringResource(R.string.welcome_card_wallet_amount),
            frameColor = phoneFrame,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-4).dp, y = 22.dp)
                .width(142.dp)
                .graphicsLayer { rotationZ = 8f },
        )

        // Tarjeta bancaria: chip lima e ícono sin contacto.
        DebitFanCard(
            name = stringResource(R.string.welcome_card_debit),
            amount = stringResource(R.string.welcome_card_debit_amount),
            background = debitBg,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 112.dp)
                .width(142.dp)
                .graphicsLayer { rotationZ = -1f },
        )
    }
}

@Composable
private fun CashFanCard(
    name: String,
    amount: String,
    background: Color,
    stitchColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val shape = RoundedCornerShape(
        topStart = 10.dp,
        topEnd = 22.dp,
        bottomEnd = 22.dp,
        bottomStart = 10.dp,
    )
    val shadowColor = Color.Black.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .heightIn(min = 100.dp)
            .shadow(14.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(background)
            .border(0.5.dp, colors.border, shape),
    ) {
        // Costuras punteadas y broche lateral de la billetera.
        Canvas(modifier = Modifier.matchParentSize()) {
            val inset = 5.dp.toPx()
            drawRoundRect(
                color = stitchColor,
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2, size.height - inset * 2),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                ),
            )
            val strapWidth = 36.dp.toPx()
            val strapHeight = 26.dp.toPx()
            val strapTop = 38.dp.toPx()
            drawRoundRect(
                color = colors.lime,
                topLeft = Offset(size.width - strapWidth, strapTop),
                size = Size(strapWidth + strapHeight / 2f, strapHeight),
                cornerRadius = CornerRadius(strapHeight / 2f, strapHeight / 2f),
            )
            drawCircle(
                color = colors.textOnLime,
                radius = 4.dp.toPx(),
                center = Offset(
                    size.width - strapWidth + 13.dp.toPx(),
                    strapTop + strapHeight / 2f,
                ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = name,
                modifier = Modifier.padding(end = 22.dp),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = amount,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.text,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WalletFanCard(
    name: String,
    amount: String,
    frameColor: Color,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val shape = RoundedCornerShape(22.dp)
    val shadowColor = Color.Black.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .heightIn(min = 100.dp)
            .shadow(14.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(colors.surface)
            .border(3.dp, frameColor, shape),
    ) {
        // Muesca superior del teléfono.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(width = 38.dp, height = 8.dp)
                .background(
                    color = frameColor,
                    shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp),
                ),
        )
        Icon(
            painter = painterResource(R.drawable.ic_qrcode),
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 14.dp, end = 10.dp)
                .size(18.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp)
                .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = name,
                modifier = Modifier.padding(end = 24.dp),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = amount,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.text,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DebitFanCard(
    name: String,
    amount: String,
    background: Color,
    modifier: Modifier = Modifier,
) {
    val colors = TukiTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val shadowColor = Color.Black.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .heightIn(min = 100.dp)
            .shadow(14.dp, shape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(shape)
            .background(background)
            .border(0.5.dp, colors.border, shape),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_wifi),
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 10.dp)
                .size(18.dp)
                .graphicsLayer { rotationZ = 90f },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Chip lima de la tarjeta.
            Box(
                modifier = Modifier
                    .size(width = 24.dp, height = 18.dp)
                    .background(colors.lime, RoundedCornerShape(5.dp)),
            )
            Text(
                text = name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = amount,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colors.text,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun WelcomeScreenLightPreview() {
    TukiTheme(darkTheme = false) {
        WelcomeScreen(onContinueWithEmail = {})
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun WelcomeScreenDarkPreview() {
    TukiTheme(darkTheme = true) {
        WelcomeScreen(onContinueWithEmail = {})
    }
}
