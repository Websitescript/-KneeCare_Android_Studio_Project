package com.kneecare.rehab;

/** The 15 exercises. */
final class Ex {
    private Ex() { }
    static final int N = 15;

    static final String[] NAME = {
        "Ankle Toe Movement", "Knee Press", "Heel Press", "Heel Slide", "VMO Strengthening",
        "Straight Leg Raise (SLR)", "Side SLR", "Hamstring Curl", "Prone SLR", "Leg Extension",
        "Half Squats", "Cycling", "Cross Trainer", "Back & Core Strengthening", "Walking (No Treadmill)"
    };

    static final String[] SHORT = {
        "Move your foot up and down", "Press the back of your knee into a towel", "Press your heel down into the bed",
        "Slide your heel toward your buttocks", "Press down on a small rolled towel", "Lift your straight leg gently",
        "Lift the top leg while lying on your side", "Bend your knee, heel toward buttocks", "Lift your straight leg, lying on your stomach",
        "Slowly straighten your knee", "Partial squat holding a support", "Pedal slowly at low resistance",
        "Use low, comfortable resistance", "Gentle bird-dog exercise", "Walk on a flat, even surface"
    };

    static final String[] TARGET = {
        "15–20 reps", "15 reps · hold 5 sec", "15 reps · hold 5 sec", "15 reps",
        "15 reps · hold 5 sec", "10–15 reps", "10–15 reps", "10–15 reps", "10–15 reps",
        "10–15 reps", "8–10 reps", "5–10 min", "5–10 min", "8–10 reps each side", "5–15 min"
    };

    static final String[][] STEPS = {
        {"Sit or lie down with your leg straight.", "Point your toes away, then pull them gently toward you.", "Repeat 15–20 times, slowly."},
        {"Lie on your back with your leg straight.", "Put a small towel roll under the back of your knee.", "Gently press the knee down into the towel and hold for 5 seconds."},
        {"Lie on your back with your leg straight.", "Press your heel down into the bed or floor.", "Hold for 5 seconds, then relax."},
        {"Lie on your back with your legs straight.", "Slide your heel toward your buttocks, bending the knee.", "Slowly straighten your knee again."},
        {"Lie on your back with a small rolled towel under the knee.", "Gently press the knee down into the towel.", "Hold for 5 seconds, then relax."},
        {"Lie on your back and keep the other knee bent.", "Tighten your thigh and lift the straight leg gently.", "Lower it slowly and under control."},
        {"Lie on your side with your hips stacked.", "Lift the top leg without rolling your hips.", "Lower it slowly."},
        {"Lie on your stomach with your legs straight.", "Bend your knee, bringing your heel toward your buttocks.", "Lower slowly and repeat."},
        {"Lie on your stomach with your legs straight.", "Lift the straight leg slightly off the floor.", "Lower it slowly."},
        {"Sit upright on a chair.", "Slowly straighten your knee within a comfortable range.", "Lower the foot back down slowly."},
        {"Hold a stable support.", "Bend your knees a little, keeping them over your feet.", "Straighten up slowly."},
        {"Use a stationary cycle at low resistance.", "Pedal slowly and smoothly.", "Only if comfortable and approved by your physiotherapist."},
        {"Use a cross trainer at a low, comfortable resistance.", "Keep your posture upright and steady.", "Only if approved by your physiotherapist."},
        {"Start on hands and knees with a steady back.", "Extend the opposite arm and leg while keeping your back still.", "Return slowly and switch sides."},
        {"Walk on a flat, even surface.", "Keep a comfortable pace.", "Avoid the treadmill, as advised."}
    };

    static final String[] TIP = {
        "Move slowly and control the motion.", "Keep the movement gentle. Stop if it hurts.", "Keep your thigh muscle tight as you press.",
        "Keep the movement smooth and pain-free.", "Squeeze the muscle just above your knee.", "Keep your knee straight throughout.",
        "Keep your hips still; avoid rolling backward.", "Don't force the bend. Stay within comfort.", "Keep your hips flat on the floor.",
        "Don't lock the knee hard at the top.", "Keep your knees in line with your toes.", "Start with low resistance and short sessions.",
        "Stop and rest if pain or swelling increases.", "Keep your back flat like a table.", "Wear supportive shoes and avoid uneven ground."
    };
}
