package com.example.data.local

import com.example.data.model.EquipmentType
import com.example.data.model.MuscleGroup

object ExerciseSeedData {

    fun defaultExercises(): List<ExerciseEntity> = listOf(
        // CHEST (7)
        ex("Barbell Bench Press", MuscleGroup.CHEST, listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS), EquipmentType.BARBELL, "Retract scapulae, lower bar to mid-chest, press explosively."),
        ex("Incline Dumbbell Press", MuscleGroup.CHEST, listOf(MuscleGroup.SHOULDERS, MuscleGroup.TRICEPS), EquipmentType.DUMBBELL, "30-degree incline bench, control eccentric, press up and slightly in."),
        ex("Decline Barbell Press", MuscleGroup.CHEST, listOf(MuscleGroup.TRICEPS), EquipmentType.BARBELL, "Target lower pectorals with controlled descent and full lockout."),
        ex("Cable Chest Fly", MuscleGroup.CHEST, listOf(MuscleGroup.SHOULDERS), EquipmentType.CABLE, "Keep a soft bend in elbows and squeeze pecs across midline."),
        ex("Pec Deck Machine Fly", MuscleGroup.CHEST, emptyList(), EquipmentType.MACHINE, "Keep shoulders pinned back and bring pads together smoothly."),
        ex("Weighted Chest Dips", MuscleGroup.CHEST, listOf(MuscleGroup.TRICEPS, MuscleGroup.SHOULDERS), EquipmentType.BODYWEIGHT, "Lean torso forward 20 degrees to emphasize lower chest stretch."),
        ex("Push-Ups", MuscleGroup.CHEST, listOf(MuscleGroup.TRICEPS, MuscleGroup.CORE), EquipmentType.BODYWEIGHT, "Maintain rigid plank alignment from heels to crown."),

        // BACK (7)
        ex("Conventional Deadlift", MuscleGroup.BACK, listOf(MuscleGroup.HAMSTRINGS, MuscleGroup.GLUTES, MuscleGroup.FOREARMS), EquipmentType.BARBELL, "Brace core, push floor away with legs, lock hips smoothly."),
        ex("Barbell Bent-Over Row", MuscleGroup.BACK, listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS), EquipmentType.BARBELL, "Hinge at hips to 45 degrees and row bar toward lower ribs."),
        ex("Pull-Ups", MuscleGroup.BACK, listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS), EquipmentType.BODYWEIGHT, "Full dead hang to chin over bar, drive elbows down."),
        ex("Lat Pulldown", MuscleGroup.BACK, listOf(MuscleGroup.BICEPS), EquipmentType.CABLE, "Pull bar to upper collarbone while depressing shoulder blades."),
        ex("Seated Cable Row", MuscleGroup.BACK, listOf(MuscleGroup.BICEPS, MuscleGroup.SHOULDERS), EquipmentType.CABLE, "Pull handle to abdomen without swinging torso excessively."),
        ex("Single-Arm Dumbbell Row", MuscleGroup.BACK, listOf(MuscleGroup.BICEPS, MuscleGroup.FOREARMS), EquipmentType.DUMBBELL, "Brace on bench and sweep dumbbell back toward hip pocket."),
        ex("Chest-Supported T-Bar Row", MuscleGroup.BACK, listOf(MuscleGroup.BICEPS), EquipmentType.MACHINE, "Eliminate momentum to isolate mid-back thickness and rhomboids."),

        // SHOULDERS (6)
        ex("Overhead Barbell Press", MuscleGroup.SHOULDERS, listOf(MuscleGroup.TRICEPS, MuscleGroup.CORE), EquipmentType.BARBELL, "Brace glutes and core, press vertically overhead past chin."),
        ex("Seated Dumbbell Shoulder Press", MuscleGroup.SHOULDERS, listOf(MuscleGroup.TRICEPS), EquipmentType.DUMBBELL, "Press smoothly in scapular plane without flaring ribs."),
        ex("Dumbbell Lateral Raise", MuscleGroup.SHOULDERS, emptyList(), EquipmentType.DUMBBELL, "Lead with elbows to shoulder height with controlled lowering."),
        ex("Cable Face Pull", MuscleGroup.SHOULDERS, listOf(MuscleGroup.BACK), EquipmentType.CABLE, "Pull rope to forehead with external rotation for rear delts."),
        ex("Rear Delt Machine Fly", MuscleGroup.SHOULDERS, listOf(MuscleGroup.BACK), EquipmentType.MACHINE, "Sweep arms back with neutral shoulders to target posterior delts."),
        ex("Arnold Press", MuscleGroup.SHOULDERS, listOf(MuscleGroup.TRICEPS), EquipmentType.DUMBBELL, "Rotate palms from supinated to pronated smoothly through press."),

        // BICEPS (5)
        ex("Barbell Curl", MuscleGroup.BICEPS, listOf(MuscleGroup.FOREARMS), EquipmentType.BARBELL, "Keep elbows locked at sides and curl with zero body swing."),
        ex("Incline Dumbbell Curl", MuscleGroup.BICEPS, listOf(MuscleGroup.FOREARMS), EquipmentType.DUMBBELL, "45-degree bench places long head under deep stretch."),
        ex("Hammer Curl", MuscleGroup.BICEPS, listOf(MuscleGroup.FOREARMS), EquipmentType.DUMBBELL, "Neutral grip targets brachialis and brachioradialis."),
        ex("Cable Rope Curl", MuscleGroup.BICEPS, listOf(MuscleGroup.FOREARMS), EquipmentType.CABLE, "Constant cable tension through peak contraction."),
        ex("Preacher Curl Machine", MuscleGroup.BICEPS, emptyList(), EquipmentType.MACHINE, "Strict elbow support isolates biceps short head cleanly."),

        // TRICEPS (5)
        ex("Cable Triceps Pushdown", MuscleGroup.TRICEPS, emptyList(), EquipmentType.CABLE, "Pin upper arms to ribs and extend fully with rope flare."),
        ex("EZ-Bar Skullcrusher", MuscleGroup.TRICEPS, emptyList(), EquipmentType.BARBELL, "Lower bar behind crown for maximum long-head stretch."),
        ex("Overhead Cable Extension", MuscleGroup.TRICEPS, emptyList(), EquipmentType.CABLE, "Arms elevated overhead to emphasize triceps long head."),
        ex("Close-Grip Bench Press", MuscleGroup.TRICEPS, listOf(MuscleGroup.CHEST, MuscleGroup.SHOULDERS), EquipmentType.BARBELL, "Shoulder-width grip, tuck elbows 30 degrees, press hard."),
        ex("Bench Triceps Dips", MuscleGroup.TRICEPS, listOf(MuscleGroup.SHOULDERS), EquipmentType.BODYWEIGHT, "Lower hips vertically keeping shoulders stacked and controlled."),

        // FOREARMS (4)
        ex("Barbell Wrist Curl", MuscleGroup.FOREARMS, emptyList(), EquipmentType.BARBELL, "Rest forearms on bench and curl wrists through full ROM."),
        ex("Reverse Barbell Curl", MuscleGroup.FOREARMS, listOf(MuscleGroup.BICEPS), EquipmentType.BARBELL, "Pronated overhand grip to build forearm extensors."),
        ex("Dumbbell Farmer's Walk", MuscleGroup.FOREARMS, listOf(MuscleGroup.CORE, MuscleGroup.BACK), EquipmentType.DUMBBELL, "Heavy braced carry with tall posture and crushing grip."),
        ex("Dead Hang", MuscleGroup.FOREARMS, listOf(MuscleGroup.BACK), EquipmentType.BODYWEIGHT, "Hang from pull-up bar to build grip endurance and decompression."),

        // CORE (5)
        ex("Hanging Leg Raise", MuscleGroup.CORE, listOf(MuscleGroup.FOREARMS), EquipmentType.BODYWEIGHT, "Posteriorly tilt pelvis as knees or toes rise toward bar."),
        ex("Cable Crunch", MuscleGroup.CORE, emptyList(), EquipmentType.CABLE, "Kneel and flex spine downward using abs, not hip hinge."),
        ex("Weighted Plank Hold", MuscleGroup.CORE, listOf(MuscleGroup.SHOULDERS), EquipmentType.BODYWEIGHT, "Squeeze glutes and brace abs hard; great with Timed Hold timer."),
        ex("Ab Wheel Rollout", MuscleGroup.CORE, listOf(MuscleGroup.BACK, MuscleGroup.SHOULDERS), EquipmentType.BODYWEIGHT, "Extend slowly without letting lower back sag."),
        ex("Cable Woodchopper", MuscleGroup.CORE, listOf(MuscleGroup.SHOULDERS), EquipmentType.CABLE, "Explosive diagonal torso rotation targeting obliques."),

        // QUADS (6)
        ex("Barbell Back Squat", MuscleGroup.QUADS, listOf(MuscleGroup.GLUTES, MuscleGroup.CORE), EquipmentType.BARBELL, "Brace hard, descend to parallel or below, drive evenly through mid-foot."),
        ex("Front Squat", MuscleGroup.QUADS, listOf(MuscleGroup.CORE, MuscleGroup.GLUTES), EquipmentType.BARBELL, "Upright torso with clean rack position maximizes quad torque."),
        ex("45-Degree Leg Press", MuscleGroup.QUADS, listOf(MuscleGroup.GLUTES), EquipmentType.MACHINE, "Low-mid foot stance, control deep knee flexion without lifting hips."),
        ex("Hack Squat Machine", MuscleGroup.QUADS, listOf(MuscleGroup.GLUTES), EquipmentType.MACHINE, "Back flat against pad, descend full depth and drive smoothly."),
        ex("Bulgarian Split Squat", MuscleGroup.QUADS, listOf(MuscleGroup.GLUTES, MuscleGroup.HAMSTRINGS), EquipmentType.DUMBBELL, "Rear foot elevated, drop knee vertically for deep unilateral stimulus."),
        ex("Leg Extension Machine", MuscleGroup.QUADS, emptyList(), EquipmentType.MACHINE, "Pause 1 second at peak lockout to fully stimulate rectus femoris."),

        // HAMSTRINGS (5)
        ex("Romanian Deadlift (RDL)", MuscleGroup.HAMSTRINGS, listOf(MuscleGroup.GLUTES, MuscleGroup.BACK), EquipmentType.BARBELL, "Soft knee bend, push hips straight back until deep hamstring stretch."),
        ex("Dumbbell Romanian Deadlift", MuscleGroup.HAMSTRINGS, listOf(MuscleGroup.GLUTES), EquipmentType.DUMBBELL, "Keep dumbbells tight against thighs and hinge smoothly."),
        ex("Seated Leg Curl", MuscleGroup.HAMSTRINGS, emptyList(), EquipmentType.MACHINE, "Lock lap pad tight and curl heels fully under seat."),
        ex("Lying Leg Curl", MuscleGroup.HAMSTRINGS, listOf(MuscleGroup.CALVES), EquipmentType.MACHINE, "Keep hips pressed into pad while flexing hamstrings."),
        ex("Nordic Hamstring Curl", MuscleGroup.HAMSTRINGS, listOf(MuscleGroup.GLUTES, MuscleGroup.CORE), EquipmentType.BODYWEIGHT, "Control slow eccentric descent to build bullet-proof hamstrings."),

        // GLUTES (4)
        ex("Barbell Hip Thrust", MuscleGroup.GLUTES, listOf(MuscleGroup.HAMSTRINGS), EquipmentType.BARBELL, "Drive heels into floor, chin tucked, full glute lockout at top."),
        ex("Cable Glute Kickback", MuscleGroup.GLUTES, listOf(MuscleGroup.HAMSTRINGS), EquipmentType.CABLE, "Extend leg straight back without hyperextending lumbar spine."),
        ex("Sumo Deadlift", MuscleGroup.GLUTES, listOf(MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS, MuscleGroup.BACK), EquipmentType.BARBELL, "Wide stance, push knees out, wedge hips close to the bar."),
        ex("Dumbbell Walking Lunge", MuscleGroup.GLUTES, listOf(MuscleGroup.QUADS, MuscleGroup.HAMSTRINGS), EquipmentType.DUMBBELL, "Long controlled stride driving up through front heel."),

        // CALVES (4)
        ex("Standing Calf Raise Machine", MuscleGroup.CALVES, emptyList(), EquipmentType.MACHINE, "Full 2-second stretch at bottom, explosive rise onto big toe."),
        ex("Seated Calf Raise", MuscleGroup.CALVES, emptyList(), EquipmentType.MACHINE, "Bent-knee position isolates the soleus muscle."),
        ex("Leg Press Calf Press", MuscleGroup.CALVES, emptyList(), EquipmentType.MACHINE, "Balls of feet on lower sled edge, control full ankle flexion."),
        ex("Single-Leg Dumbbell Calf Raise", MuscleGroup.CALVES, emptyList(), EquipmentType.DUMBBELL, "Unilateral deficit raise off step for balanced calf growth.")
    )

    private fun ex(
        name: String,
        primary: MuscleGroup,
        secondary: List<MuscleGroup>,
        equipment: EquipmentType,
        instructions: String
    ) = ExerciseEntity(
        name = name,
        primaryMuscle = primary.name,
        secondaryMuscles = secondary.joinToString(",") { it.name },
        equipment = equipment.name,
        instructions = instructions,
        isCustom = false
    )

    data class StarterRoutineSpec(
        val name: String,
        val description: String,
        val exerciseNames: List<String>
    )

    fun starterRoutines(): List<StarterRoutineSpec> = listOf(
        StarterRoutineSpec(
            name = "Push Power",
            description = "Chest, front/side delts & triceps compound focus",
            exerciseNames = listOf(
                "Barbell Bench Press",
                "Incline Dumbbell Press",
                "Overhead Barbell Press",
                "Dumbbell Lateral Raise",
                "Cable Triceps Pushdown"
            )
        ),
        StarterRoutineSpec(
            name = "Pull Hypertrophy",
            description = "Lats, upper back thickness, rear delts & biceps",
            exerciseNames = listOf(
                "Pull-Ups",
                "Barbell Bent-Over Row",
                "Lat Pulldown",
                "Cable Face Pull",
                "Incline Dumbbell Curl"
            )
        ),
        StarterRoutineSpec(
            name = "Lower Body Iron",
            description = "Quads, hamstrings, glutes & calves strength builder",
            exerciseNames = listOf(
                "Barbell Back Squat",
                "Romanian Deadlift (RDL)",
                "45-Degree Leg Press",
                "Seated Leg Curl",
                "Standing Calf Raise Machine"
            )
        )
    )
}
