package io.github.fitbit.patches

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import io.github.fitbit.patches.shared.Constants.COMPATIBILITY_HEALTH

/**
 * Removes only the local paired-device/account capability gate from Ask Coach.
 * Consent, physical-location safety, Premium status, and purchase flows remain
 * unchanged.
 */
@Suppress("unused")
val unlockAskCoachPatch = patch(
    name = "Ask Coach: allow trackerless chat",
    description = "Removes the paired Fitbit/Google-device capability gate from Ask Coach.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEALTH)

    execute {
        val match = AiEligibilityFingerprint.match()
        val target = match.instructionMatches.single().index
        match.method.replaceInstructions(
            target,
            "sget-object v1, Lvfz;->a:Lvfz;",
        )
    }
}
