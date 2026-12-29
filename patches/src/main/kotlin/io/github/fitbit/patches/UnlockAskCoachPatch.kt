package io.github.fitbit.patches

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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
        val method = match.method

        // Lvgd checks the account, country and app-access capabilities with three
        // `if-eqz v3, :cond_4` branches. :cond_4 emits Lvgb (Ineligible). Turn
        // those three branches into nops so a failed device-eligibility check
        // falls through to the existing consent/location decision instead.
        val branchIndexes = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
            if (
                instruction.opcode == Opcode.IF_EQZ &&
                (instruction as? OneRegisterInstruction)?.registerA == 3
            ) {
                index
            } else {
                null
            }
        }
        check(branchIndexes.size == 3) {
            "Expected 3 capability branches in Lvgd, found ${branchIndexes.size}"
        }

        branchIndexes.forEach { index ->
            method.replaceInstructions(index, "nop")
        }
    }
}
