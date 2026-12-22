package kenzo.app.navira.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class DonateWalletsTest {
    @Test
    fun `wallet destinations match the supplied addresses exactly`() {
        assertEquals(
            listOf("BitCoin", "USDT (TRC20)", "BNB SmartChain", "TON (GRAM)", "Stellar (XLM)", "DogeCoin"),
            DonateWallets.all.map { it.network },
        )
        assertEquals(
            listOf(
                "bc1qd7e9cvj0fqtudth4xpqqf3xyyudfvtvc5vfvf4",
                "TKhBVQsuxVpjXSkLCGwLTAd2jqGM8NCxrt",
                "0x3766aA5a7156EBbcd83c226A94BD943677581bBF",
                "UQBZ_RH2BTdHf4lvVeATcszrc2-R7ktiAOqvqB3a4ZU-wp9F",
                "GAXZNSSSGJTOEJR2EBW3KF2R6HRNR4HBSJSVLEGWH6O46ETDCGWD5AWV",
                "DKmoqbzTESj2p7RRLXkWncAyUJ6BDfA9Lk",
            ),
            DonateWallets.all.map { it.address },
        )
        assertEquals(6, DonateWallets.all.size)
    }
}
