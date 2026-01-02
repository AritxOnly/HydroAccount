package com.aritxonly.hydroaccount

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SmokeTest {
    @Test fun sanity() {
        val x = 1 + 1
        assertThat(x).isEqualTo(2)
    }
}