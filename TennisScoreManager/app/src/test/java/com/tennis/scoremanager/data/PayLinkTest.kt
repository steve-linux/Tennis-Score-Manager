// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PayLinkTest {
    @Test fun findsTheLinkInTheText() {
        assertEquals("https://paypal.me/tcprova", PayLink.find("In segreteria o con PayPal: paypal.me/tcprova."))
        assertEquals("https://www.satispay.com/app/pay/abc", PayLink.find("Satispay https://www.satispay.com/app/pay/abc, grazie"))
        assertNull(PayLink.find("In contanti in segreteria"))
    }

    @Test fun paypalGetsTheAmount() {
        assertEquals("https://paypal.me/tcprova/12.50EUR", PayLink.withAmount("https://paypal.me/tcprova", 1250))
        assertEquals("https://paypal.me/tcprova", PayLink.withAmount("https://paypal.me/tcprova", 0))
        assertEquals("https://www.satispay.com/app/pay/abc", PayLink.withAmount("https://www.satispay.com/app/pay/abc", 1250))
    }
}
