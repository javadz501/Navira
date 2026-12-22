package kenzo.app.navira.ui

import kenzo.app.navira.ui.icons.Sym
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kenzo.app.navira.R

internal data class DonateWallet(val network: String, val address: String)

internal object DonateWallets {
    val all = listOf(
        DonateWallet("BitCoin", "bc1qd7e9cvj0fqtudth4xpqqf3xyyudfvtvc5vfvf4"),
        DonateWallet("USDT (TRC20)", "TKhBVQsuxVpjXSkLCGwLTAd2jqGM8NCxrt"),
        DonateWallet("BNB SmartChain", "0x3766aA5a7156EBbcd83c226A94BD943677581bBF"),
        DonateWallet("TON (GRAM)", "UQBZ_RH2BTdHf4lvVeATcszrc2-R7ktiAOqvqB3a4ZU-wp9F"),
        DonateWallet("Stellar (XLM)", "GAXZNSSSGJTOEJR2EBW3KF2R6HRNR4HBSJSVLEGWH6O46ETDCGWD5AWV"),
        DonateWallet("DogeCoin", "DKmoqbzTESj2p7RRLXkWncAyUJ6BDfA9Lk"),
    )
}

/** Shared wallet dialog for the one-time prompt and the permanent Settings support entry. */
@Composable
fun DonateWalletDialog(
    onDismiss: () -> Unit,
    oneTimePrompt: Boolean = false,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val title = stringResource(if (oneTimePrompt) R.string.welcome_donate_title else R.string.settings_support)
    val intro = stringResource(if (oneTimePrompt) R.string.welcome_donate_body else R.string.donate_wallet_intro)

    NaviraDialog(
        onDismissRequest = onDismiss,
        title = title,
        confirmText = stringResource(R.string.welcome_donate_confirm),
        onConfirm = onDismiss,
        dismissText = stringResource(R.string.welcome_donate_dismiss),
        onDismiss = onDismiss,
        singleActionText = if (oneTimePrompt) null else stringResource(R.string.donate_wallet_close),
        icon = {
            Icon(
                Sym.Favorite,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Text(intro)
            Spacer(Modifier.height(12.dp))
            DonateWallets.all.forEach { wallet ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            wallet.network,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = wallet.address,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(4.dp))
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(wallet.address))
                                    android.widget.Toast.makeText(
                                        context,
                                        context.getString(R.string.donate_wallet_copied),
                                        android.widget.Toast.LENGTH_SHORT,
                                    ).show()
                                },
                            ) {
                                Text(stringResource(R.string.donate_wallet_copy))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        },
    )
}
