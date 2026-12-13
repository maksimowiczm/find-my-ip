package com.maksimowiczm.findmyip.features.onboarding

internal sealed interface OnboardingDatabase {
    data class FindMyIp4(val path: String) : OnboardingDatabase

    data class FindMyIp5(val path: String) : OnboardingDatabase
}
