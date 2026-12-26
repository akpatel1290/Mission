package com.example.data.content

import com.example.data.model.ExerciseItem
import com.example.data.model.OfficialPortal
import com.example.data.model.ParamilitaryForceInfo
import com.example.data.model.QuizQuestionDoc
import com.example.data.model.TrainingMonth

object AcademyCatalog {

    val exercises: List<ExerciseItem> = listOf(
        ExerciseItem(
            key = "running",
            nameEn = "Endurance Running",
            nameHi = "एंड्योरेंस रनिंग (दौड़)",
            categoryEn = "Cardio",
            categoryHi = "कार्डियो",
            targetRepsEn = "20–35 min steady pace",
            targetRepsHi = "20–35 मिनट मध्यम गति",
            restEn = "Walk 3 min after finish",
            restHi = "समाप्ति पर 3 मिनट पैदल चलें",
            stepsEn = listOf(
                "Start with 5 minutes of brisk walking and dynamic ankle/leg swings.",
                "Maintain an upright torso with relaxed shoulders and bent elbows at 90 degrees.",
                "Land lightly under your hips and breathe rhythmically (3 steps in, 2 steps out).",
                "Cool down with light walking and calf/hamstring stretching."
            ),
            stepsHi = listOf(
                "5 मिनट तेज चलने और डायनामिक लेग स्विंग से शुरुआत करें।",
                "कमर सीधी रखें, कंधे ढीले छोड़ें और कोहनी को 90 डिग्री मोड़कर चलाएं।",
                "कदम हल्के रखें और लय में सांस लें (3 कदम सांस लें, 2 कदम छोड़ें)।",
                "अंत में धीरे चलें और पिंडली व हैमस्ट्रिंग स्ट्रेचिंग करें।"
            ),
            postureEn = "Tall spine, eyes looking 15–20 m ahead, compact arm swing.",
            postureHi = "सीधी रीढ़, नज़र 15–20 मीटर आगे, हाथों का संतुलित संचालन।",
            mistakesEn = listOf("Overstriding on heels", "Hunching shoulders", "Skipping warm-up"),
            mistakesHi = listOf("एड़ी पर बहुत लंबे कदम रखना", "कंधे झुकाकर दौड़ना", "वार्म-अप छोड़ना"),
            beginnerVarEn = "Run 2 min, walk 1 min intervals for 18 min.",
            beginnerVarHi = "2 मिनट दौड़ें और 1 मिनट चलें (कुल 18 मिनट)।",
            advancedVarEn = "Tempo run at steady race pace with 4×100m strides.",
            advancedVarHi = "मध्यम-तेज़ गति से टेम्पो रन और अंत में 4×100m स्ट्राइड्स।",
            safetyEn = "Stop immediately on sharp knee/shin pain. Hydrate before and after.",
            safetyHi = "घुटने या शिन में तेज़ दर्द हो तो तुरंत रुकें। पहले और बाद में पानी पिएं।",
            defaultTimerSec = 1200
        ),
        ExerciseItem(
            key = "sprint",
            nameEn = "Interval Sprints",
            nameHi = "इंटरवल स्प्रिंट",
            categoryEn = "Speed",
            categoryHi = "गति",
            targetRepsEn = "6 × 100m bursts",
            targetRepsHi = "6 × 100 मीटर स्प्रिंट",
            restEn = "90 sec slow walk between sets",
            restHi = "हर सेट के बीच 90 सेकंड पैदल चलें",
            stepsEn = listOf(
                "Complete 8 minutes of jogging and high-knee drills first.",
                "Accelerate smoothly to 85–90% effort over 100m.",
                "Drive elbows straight back and lift knees cleanly.",
                "Walk back slowly until breathing steadies before the next rep."
            ),
            stepsHi = listOf(
                "पहले 8 मिनट जॉगिंग और हाई-नी ड्रिल करें।",
                "100 मीटर में 85–90% ताकत तक सहजता से गति बढ़ाएं।",
                "कोहनियों को सीधा पीछे ले जाएं और घुटनों को ऊपर उठाएं।",
                "अगले सेट से पहले धीरे चलकर सांस सामान्य करें।"
            ),
            postureEn = "Slight forward lean during acceleration, relaxed jaw.",
            postureHi = "तेज़ी पकड़ते समय शरीर हल्का आगे झुकाएं, जबड़ा तनावमुक्त रखें।",
            mistakesEn = listOf("Sprinting cold without warm-up", "100% max strain on day 1"),
            mistakesHi = listOf("बिना वार्म-अप के स्प्रिंट लगाना", "पहले दिन पूरी ताकत से दौड़ना"),
            beginnerVarEn = "4 × 60m controlled fast strides at 75% effort.",
            beginnerVarHi = "75% गति से 4 × 60 मीटर स्ट्राइड्स।",
            advancedVarEn = "8 × 150m progressive track intervals.",
            advancedVarHi = "ट्रैक पर 8 × 150 मीटर प्रोग्रेसिव इंटरवल।",
            safetyEn = "Always run sprints on flat, dry, non-slippery ground.",
            safetyHi = "हमेशा समतल और सूखे मैदान पर ही स्प्रिंट करें।",
            defaultTimerSec = 90
        ),
        ExerciseItem(
            key = "pushups",
            nameEn = "Push-Ups",
            nameHi = "पुश-अप्स (दंड)",
            categoryEn = "Upper Body",
            categoryHi = "ऊपरी शरीर",
            targetRepsEn = "3 sets × 12–20 reps",
            targetRepsHi = "3 सेट × 12–20 दोहराव",
            restEn = "60 sec rest",
            restHi = "60 सेकंड विश्राम",
            stepsEn = listOf(
                "Place hands slightly wider than shoulder width under your shoulders.",
                "Engage core and glutes to form a straight line from head to heels.",
                "Lower chest under control until elbows reach roughly 45 degrees.",
                "Press evenly through palms back to full arm extension."
            ),
            stepsHi = listOf(
                "हाथों को कंधों से थोड़ा चौड़ा और कंधों के ठीक नीचे रखें।",
                "पेट और कूल्हों को टाइट रखकर सिर से एड़ी तक सीधी रेखा बनाएं।",
                "छाती को नियंत्रित ढंग से नीचे लाएं और कोहनी करीब 45 डिग्री रखें।",
                "हथेलियों से ज़ोर लगाकर वापस ऊपर आएं।"
            ),
            postureEn = "Neutral neck, tight core, hips neither sagging nor piked.",
            postureHi = "गर्दन सीधी, कोर मज़बूत, कमर नीचे न झुके न ऊपर उठे।",
            mistakesEn = listOf("Flaring elbows out 90°", "Half reps", "Sagging lower back"),
            mistakesHi = listOf("कोहनी बहुत बाहर फैलाना", "आधे पुश-अप करना", "कमर नीचे झुकना"),
            beginnerVarEn = "Incline push-ups with hands on a sturdy bench or knee push-ups.",
            beginnerVarHi = "ऊंची बेंच पर या घुटने टिकाकर पुश-अप्स।",
            advancedVarEn = "Slow 3-second lowering or decline push-ups.",
            advancedVarHi = "3 सेकंड धीमे नीचे उतरना या डिक्लाइन पुश-अप्स।",
            safetyEn = "Stop if wrist or shoulder pain develops.",
            safetyHi = "कलाई या कंधे में तेज़ दर्द होने पर रुकें।",
            defaultTimerSec = 60
        ),
        ExerciseItem(
            key = "situps",
            nameEn = "Sit-Ups & Core Crunches",
            nameHi = "सिट-अप्स और कोर क्रंचेज़",
            categoryEn = "Core",
            categoryHi = "कोर",
            targetRepsEn = "3 sets × 15–25 reps",
            targetRepsHi = "3 सेट × 15–25 दोहराव",
            restEn = "45–60 sec rest",
            restHi = "45–60 सेकंड विश्राम",
            stepsEn = listOf(
                "Lie on a mat with knees bent and feet flat on the ground.",
                "Cross arms over your chest rather than pulling your neck.",
                "Exhale as you curl torso upward using abdominal muscles.",
                "Lower slowly back down with control."
            ),
            stepsHi = listOf(
                "मैट पर लेट जाएं, घुटने मोड़कर पैर ज़मीन पर टिकाएं।",
                "गर्दन खींचने के बजाय हाथों को छाती पर क्रॉस रखें।",
                "सांस छोड़ते हुए पेट की मांसपेशियों से ऊपरी शरीर उठाएं।",
                "नियंत्रित ढंग से धीरे नीचे वापस आएं।"
            ),
            postureEn = "Chin gently tucked, hands off the neck.",
            postureHi = "ठोड़ी हल्की अंदर, गर्दन पर हाथों का दबाव न डालें।",
            mistakesEn = listOf("Yanking neck upward", "Using momentum"),
            mistakesHi = listOf("गर्दन को झटके से खींचना", "बिना कंट्रोल झटका देना"),
            beginnerVarEn = "Basic partial crunches (lifting shoulder blades only).",
            beginnerVarHi = "केवल कंधे के ब्लेड ऊपर उठाने वाले क्रंचेज़।",
            advancedVarEn = "Slow tempo sit-ups with a 2-second pause at the top.",
            advancedVarHi = "ऊपर 2 सेकंड रोककर धीमे सिट-अप्स।",
            safetyEn = "Use a cushioned mat to protect your tailbone and lower back.",
            safetyHi = "कमर और रीढ़ की सुरक्षा के लिए मैट का उपयोग करें।",
            defaultTimerSec = 60
        ),
        ExerciseItem(
            key = "squats",
            nameEn = "Bodyweight Squats",
            nameHi = "बॉडीवेट स्क्वाट्स (उठक-बैठक)",
            categoryEn = "Legs",
            categoryHi = "पैर",
            targetRepsEn = "3 sets × 20 reps",
            targetRepsHi = "3 सेट × 20 दोहराव",
            restEn = "60 sec rest",
            restHi = "60 सेकंड विश्राम",
            stepsEn = listOf(
                "Stand with feet shoulder-width apart and toes slightly turned out.",
                "Push hips back and bend knees while keeping your chest upright.",
                "Lower until thighs are near parallel (comfort permitting).",
                "Drive through mid-foot and heels to stand tall."
            ),
            stepsHi = listOf(
                "पैर कंधे की चौड़ाई पर रखें और पंजे हल्के बाहर की ओर रखें।",
                "छाती सीधी रखते हुए कूल्हों को पीछे धकेलें और घुटने मोड़ें।",
                "जांघें ज़मीन के समानांतर आने तक आराम से नीचे जाएं।",
                "पूरे पंजे और एड़ी से ज़ोर लगाकर सीधे खड़े हों।"
            ),
            postureEn = "Knees track in line with toes, heels stay flat.",
            postureHi = "घुटने पंजों की दिशा में रहें, एड़ी ज़मीन से न उठे।",
            mistakesEn = listOf("Knees caving inward", "Rounding lower back"),
            mistakesHi = listOf("घुटने अंदर की ओर मुड़ना", "कमर गोल होना"),
            beginnerVarEn = "Box squats to a chair for depth control.",
            beginnerVarHi = "कुर्सी का सहारा लेकर बॉक्स स्क्वाट।",
            advancedVarEn = "Jump squats or 3-second pause squats.",
            advancedVarHi = "जंप स्क्वाट या 3 सेकंड पॉज़ स्क्वाट।",
            safetyEn = "Keep movements smooth if you have prior knee discomfort.",
            safetyHi = "घुटने की समस्या होने पर सीमित गहराई तक ही करें।",
            defaultTimerSec = 60
        ),
        ExerciseItem(
            key = "lunges",
            nameEn = "Walking / Reverse Lunges",
            nameHi = "लंजेस",
            categoryEn = "Legs & Balance",
            categoryHi = "पैर और संतुलन",
            targetRepsEn = "3 sets × 10 each leg",
            targetRepsHi = "3 सेट × प्रत्येक पैर से 10",
            restEn = "60 sec rest",
            restHi = "60 सेकंड विश्राम",
            stepsEn = listOf(
                "Stand tall with hands on hips or at sides.",
                "Step forward or backward and lower rear knee softly toward the floor.",
                "Keep front shin vertical and torso tall.",
                "Push cleanly back to standing and switch legs."
            ),
            stepsHi = listOf(
                "सीधे खड़े हों और हाथ कमर पर या बगल में रखें।",
                "एक पैर आगे या पीछे रखें और पिछला घुटना धीरे ज़मीन की ओर लाएं।",
                "आगे की टांग सीधी और धड़ ऊंचा रखें।",
                "वापस खड़े होकर दूसरा पैर बदलें।"
            ),
            postureEn = "Both knees near 90° at bottom, stable hips.",
            postureHi = "नीचे दोनों घुटने लगभग 90 डिग्री, कूल्हे स्थिर।",
            mistakesEn = listOf("Front knee crashing past toes", "Banging rear knee on ground"),
            mistakesHi = listOf("पिछला घुटना ज़मीन से टकराना", "शरीर आगे झुक जाना"),
            beginnerVarEn = "Static split squats holding wall lightly for balance.",
            beginnerVarHi = "दीवार का हल्का सहारा लेकर स्प्लिट स्क्वाट।",
            advancedVarEn = "Alternating jump lunges for power.",
            advancedVarHi = "पावर के लिए ऑल्टरनेटिंग जंप लंजेस।",
            safetyEn = "Prefer reverse lunges if forward lunges irritate knees.",
            safetyHi = "घुटने में असुविधा हो तो रिवर्स लंजेस बेहतर हैं।",
            defaultTimerSec = 60
        ),
        ExerciseItem(
            key = "plank",
            nameEn = "Forearm Plank",
            nameHi = "प्लैंक",
            categoryEn = "Core Stability",
            categoryHi = "कोर स्थिरता",
            targetRepsEn = "3 sets × 45–60 sec",
            targetRepsHi = "3 सेट × 45–60 सेकंड",
            restEn = "45 sec rest",
            restHi = "45 सेकंड विश्राम",
            stepsEn = listOf(
                "Place forearms parallel on a mat, elbows directly below shoulders.",
                "Extend legs back and lift hips into a straight horizontal line.",
                "Brace your abs and squeeze glutes steadily while breathing normally."
            ),
            stepsHi = listOf(
                "कोहनियों को कंधों के ठीक नीचे मैट पर टिकाएं।",
                "पैरों को पीछे फैलाकर शरीर को सिर से एड़ी तक सीधी रेखा में उठाएं।",
                "पेट और कूल्हे कसकर रखें और सामान्य रूप से सांस लेते रहें।"
            ),
            postureEn = "Flat upper back, neutral gaze between hands.",
            postureHi = "पीठ सीधी, नज़र हाथों के बीच ज़मीन पर।",
            mistakesEn = listOf("Holding breath", "Hips dropping down"),
            mistakesHi = listOf("सांस रोकना", "कमर नीचे लटकना"),
            beginnerVarEn = "Knee plank for 25–30 seconds.",
            beginnerVarHi = "25–30 सेकंड घुटने टिकाकर प्लैंक।",
            advancedVarEn = "Single-leg lift plank or shoulder taps.",
            advancedVarHi = "एक पैर उठाकर प्लैंक या शोल्डर टैप।",
            safetyEn = "End the set as soon as your lower back begins to sag.",
            safetyHi = "कमर झुकते ही सेट रोक दें।",
            defaultTimerSec = 60
        ),
        ExerciseItem(
            key = "long_jump",
            nameEn = "Long Jump Technique",
            nameHi = "लंबी कूद अभ्यास",
            categoryEn = "Explosive Power",
            categoryHi = "विस्फोटक शक्ति",
            targetRepsEn = "5–8 controlled jumps",
            targetRepsHi = "5–8 नियंत्रित कूद",
            restEn = "90 sec rest",
            restHi = "90 सेकंड विश्राम",
            stepsEn = listOf(
                "Warm up ankles, calves, quads, and hips thoroughly.",
                "Take a controlled 6–8 stride approach focusing on rhythm.",
                "Drive knee upward off the takeoff foot and swing arms forward.",
                "Land safely in a soft sand pit with knees bending to absorb impact."
            ),
            stepsHi = listOf(
                "टखने, पिंडली, जांघ और कूल्हों का अच्छे से वार्म-अप करें।",
                "लय के साथ 6–8 कदम का नियंत्रित रन-अप लें।",
                "टेक-ऑफ पैर से ताकत लगाकर घुटना ऊपर और हाथ आगे खींचें।",
                "रेत के गड्ढे में घुटने मोड़कर सुरक्षित लैंडिंग करें।"
            ),
            postureEn = "Upward chest drive at takeoff, soft bent-knee landing.",
            postureHi = "टेक-ऑफ पर छाती ऊपर, लैंडिंग पर घुटने हल्के मुड़े हुए।",
            mistakesEn = listOf("Jumping on concrete", "Stiff-legged landing"),
            mistakesHi = listOf("पक्के फर्श पर कूदना", "सीधे पैरों से लैंड करना"),
            beginnerVarEn = "Standing broad jumps onto soft grass or sand.",
            beginnerVarHi = "नरम घास या रेत पर स्टैंडिंग ब्रॉड जंप।",
            advancedVarEn = "Full measured approach with marker discipline.",
            advancedVarHi = "पूरे रन-अप और टेक-ऑफ लाइन अभ्यास के साथ।",
            safetyEn = "NEVER practice full jumps on hard concrete surfaces.",
            safetyHi = "कभी भी पक्के कंक्रीट पर लंबी कूद का अभ्यास न करें।",
            defaultTimerSec = 90
        ),
        ExerciseItem(
            key = "mobility",
            nameEn = "Joint Mobility Flow",
            nameHi = "जॉइंट मोबिलिटी",
            categoryEn = "Mobility",
            categoryHi = "लचीलापन",
            targetRepsEn = "10 min daily",
            targetRepsHi = "प्रतिदिन 10 मिनट",
            restEn = "Continuous gentle flow",
            restHi = "लगातार सहज गति",
            stepsEn = listOf(
                "Perform slow neck, shoulder, and wrist circles.",
                "Complete hip opener circles and cat-cow spinal waves.",
                "Finish with deep ankle dorsiflexion rocks."
            ),
            stepsHi = listOf(
                "गर्दन, कंधे और कलाइयों को धीरे-धीरे गोल घुमाएं।",
                "हिप रोटेशन और कैट-काउ स्पाइन स्ट्रेच करें।",
                "अंत में टखनों की मोबिलिटी ड्रिल करें।"
            ),
            postureEn = "Smooth breathing and pain-free range of motion.",
            postureHi = "गहरी सांस और बिना दर्द के सहज मूवमेंट।",
            mistakesEn = listOf("Rushing circles", "Forcing stiff joints"),
            mistakesHi = listOf("जल्दबाज़ी करना", "जकड़े जोड़ों पर ज़ोर देना"),
            beginnerVarEn = "Half-range slow controlled movements.",
            beginnerVarHi = "छोटी और धीमी गति से अभ्यास।",
            advancedVarEn = "Add deep cossack squats and thoracic rotations.",
            advancedVarHi = "कॉसैक स्क्वाट और थोरेसिक रोटेशन जोड़ें।",
            safetyEn = "Zero bouncing or jerky motions.",
            safetyHi = "झटकेदार गति बिल्कुल न करें।",
            defaultTimerSec = 300
        ),
        ExerciseItem(
            key = "stretching",
            nameEn = "Post-Run Stretching",
            nameHi = "स्ट्रेचिंग (कूल-डाउन)",
            categoryEn = "Recovery",
            categoryHi = "रिकवरी",
            targetRepsEn = "30 sec per muscle group",
            targetRepsHi = "हर मांसपेशी पर 30 सेकंड",
            restEn = "Deep nasal breathing",
            restHi = "गहरी सांस लें",
            stepsEn = listOf(
                "Hold calf wall stretch, quad stretch, and seated hamstring stretch.",
                "Add butterfly groin stretch and gentle chest opener.",
                "Breathe slowly to bring heart rate down."
            ),
            stepsHi = listOf(
                "पिंडली, जांघ (क्वाड) और हैमस्ट्रिंग स्ट्रेच 30 सेकंड रोकें।",
                "बटरफ्लाई और चेस्ट ओपनर स्ट्रेच जोड़ें।",
                "दिल की धड़कन शांत करने के लिए गहरी सांस लें।"
            ),
            postureEn = "Relaxed face, gentle tension only — never sharp pain.",
            postureHi = "हल्का खिंचाव रखें, तेज़ दर्द बिल्कुल नहीं।",
            mistakesEn = listOf("Bouncing in static stretches"),
            mistakesHi = listOf("स्ट्रेच के दौरान उछलना"),
            beginnerVarEn = "20 sec holds with light support.",
            beginnerVarHi = "सहारे के साथ 20 सेकंड होल्ड।",
            advancedVarEn = "45–60 sec full recovery sequence.",
            advancedVarHi = "45–60 सेकंड का पूरा रिकवरी रूटीन।",
            safetyEn = "Stretch warm muscles after training, not cold.",
            safetyHi = "हमेशा शरीर गर्म होने पर ही स्टैटिक स्ट्रेच करें।",
            defaultTimerSec = 300
        ),
        ExerciseItem(
            key = "endurance",
            nameEn = "Circuit Endurance Drill",
            nameHi = "सर्किट एंड्योरेंस ड्रिल",
            categoryEn = "Stamina",
            categoryHi = "सहनशक्ति",
            targetRepsEn = "3 rounds (40s work / 20s rest)",
            targetRepsHi = "3 राउंड (40s काम / 20s आराम)",
            restEn = "2 min between rounds",
            restHi = "राउंड के बीच 2 मिनट विश्राम",
            stepsEn = listOf(
                "Rotate through Jumping Jacks, High Knees, Bodyweight Squats, and Mountain Climbers.",
                "Keep movement crisp and controlled.",
                "Sip small amounts of water between rounds."
            ),
            stepsHi = listOf(
                "जंपिंग जैक, हाई-नीज़, स्क्वाट्स और माउंटेन क्लाइंबर क्रम से करें।",
                "हर अभ्यास को साफ फॉर्म में करें।",
                "राउंड के बीच थोड़ा पानी पिएं।"
            ),
            postureEn = "Consistent tempo over frantic speed.",
            postureHi = "अंधाधुंध तेज़ी के बजाय स्थिर गति रखें।",
            mistakesEn = listOf("Going all-out in round 1"),
            mistakesHi = listOf("पहले ही राउंड में पूरी ऊर्जा खर्च करना"),
            beginnerVarEn = "2 rounds of 30s work / 30s rest with step-jacks.",
            beginnerVarHi = "2 राउंड (30s काम / 30s आराम)।",
            advancedVarEn = "4 rounds adding burpees cleanly.",
            advancedVarHi = "बर्पीज़ के साथ 4 राउंड।",
            safetyEn = "Slow down if dizzy or excessively short of breath.",
            safetyHi = "चक्कर आने या सांस फूलने पर तुरंत धीमे हों।",
            defaultTimerSec = 40
        ),
        ExerciseItem(
            key = "strength",
            nameEn = "Full-Body Conditioning",
            nameHi = "स्ट्रेंथ कंडीशनिंग",
            categoryEn = "Strength",
            categoryHi = "ताकत",
            targetRepsEn = "3 sets full circuit",
            targetRepsHi = "3 सेट पूरा सर्किट",
            restEn = "60–90 sec between rounds",
            restHi = "राउंड के बीच 60–90 सेकंड आराम",
            stepsEn = listOf(
                "Combine Push-Ups, Reverse Lunges, Glute Bridges, Plank, and Back Extensions.",
                "Focus on full range of motion and controlled lowering.",
                "Log total reps weekly to monitor genuine strength growth."
            ),
            stepsHi = listOf(
                "पुश-अप्स, रिवर्स लंजेस, ग्लूट ब्रिज, प्लैंक और बैक एक्सटेंशन जोड़ें।",
                "पूर्ण रेंज और नियंत्रित गति पर ध्यान दें।",
                "साप्ताहिक प्रगति देखने के लिए कुल दोहराव नोट करें।"
            ),
            postureEn = "Neutral spine across every station.",
            postureHi = "हर अभ्यास के दौरान रीढ़ सीधी रखें।",
            mistakesEn = listOf("Training heavy strength every single day without rest"),
            mistakesHi = listOf("बिना आराम लिए रोज़ भारी स्ट्रेंथ ट्रेनिंग"),
            beginnerVarEn = "2 rounds, 8–10 reps per move.",
            beginnerVarHi = "2 राउंड, हर अभ्यास के 8–10 दोहराव।",
            advancedVarEn = "4 rounds with pull-ups or slow tempo eccentrics.",
            advancedVarHi = "पुल-अप्स जोड़कर 4 राउंड।",
            safetyEn = "Allow 48 hours between hard strength sessions for recovery.",
            safetyHi = "कठिन स्ट्रेंथ सेशन के बीच 48 घंटे की रिकवरी लें।",
            defaultTimerSec = 60
        )
    )

    val program180Days: List<TrainingMonth> = listOf(
        TrainingMonth(
            monthNumber = 1,
            titleEn = "FOUNDATION",
            titleHi = "नींव (फ़ाउंडेशन)",
            phaseEn = "Days 1–30",
            phaseHi = "दिन 1–30",
            focusEn = listOf("Initial fitness baseline check", "Easy aerobic running", "Basic push-ups, squats & core", "Daily joint mobility & technique"),
            focusHi = listOf("प्रारंभिक फिटनेस आकलन", "आसान एरोबिक दौड़", "बुनियादी पुश-अप्स, स्क्वाट्स और कोर", "दैनिक मोबिलिटी और सही तकनीक"),
            runMultiplier = 0.85,
            restDaysPerWeek = 2,
            recoveryNoteEn = "Hydrate 3L daily, sleep 7–8 hours, prioritize pain-free movement.",
            recoveryNoteHi = "रोज़ पर्याप्त पानी पिएं, 7–8 घंटे सोएं और बिना दर्द के अभ्यास करें।"
        ),
        TrainingMonth(
            monthNumber = 2,
            titleEn = "STAMINA",
            titleHi = "सहनशक्ति (स्टैमिना)",
            phaseEn = "Days 31–60",
            phaseHi = "दिन 31–60",
            focusEn = listOf("Gradual running volume increase (+10%/week)", "Steady endurance conditioning", "Breathing rhythm & pacing control", "Core endurance progression"),
            focusHi = listOf("दौड़ की दूरी धीरे-धीरे बढ़ाएं (+10%/सप्ताह)", "लगातार सहनशक्ति विकास", "सांस और पेस का नियंत्रण", "कोर एंड्योरेंस प्रोग्रेशन"),
            runMultiplier = 1.0,
            restDaysPerWeek = 2,
            recoveryNoteEn = "Keep at least one active recovery walk day each week.",
            recoveryNoteHi = "हर सप्ताह कम से कम एक हल्की पैदल रिकवरी का दिन रखें।"
        ),
        TrainingMonth(
            monthNumber = 3,
            titleEn = "STRENGTH",
            titleHi = "ताकत (स्ट्रेंथ)",
            phaseEn = "Days 61–90",
            phaseHi = "दिन 61–90",
            focusEn = listOf("Progressive bodyweight strength", "Controlled interval sprints", "Single-leg balance & jump drills", "Written exam daily habit building"),
            focusHi = listOf("प्रोग्रेसिव बॉडीवेट ताकत", "नियंत्रित इंटरवल स्प्रिंट", "संतुलन और जंप ड्रिल्स", "लिखित परीक्षा की दैनिक तैयारी"),
            runMultiplier = 1.15,
            restDaysPerWeek = 1,
            recoveryNoteEn = "Stretch calves, hips, and hamstrings after every run.",
            recoveryNoteHi = "हर दौड़ के बाद पिंडली, कूल्हे और हैमस्ट्रिंग स्ट्रेच करें।"
        ),
        TrainingMonth(
            monthNumber = 4,
            titleEn = "PERFORMANCE",
            titleHi = "प्रदर्शन (परफ़ॉर्मेंस)",
            phaseEn = "Days 91–120",
            phaseHi = "दिन 91–120",
            focusEn = listOf("Goal-specific physical practice", "Running speed & pace splits", "Mid-program fitness reassessment", "Timed subject-wise quizzes"),
            focusHi = listOf("लक्ष्य-विशिष्ट शारीरिक अभ्यास", "दौड़ की गति और पेस स्प्लिट्स", "मिड-प्रोग्राम फिटनेस जांच", "समयबद्ध विषयवार क्विज़"),
            runMultiplier = 1.25,
            restDaysPerWeek = 1,
            recoveryNoteEn = "Watch for overtraining signs: heavy legs, irritability, poor sleep.",
            recoveryNoteHi = "थकान, नींद की कमी या लगातार भारीपन दिखे तो लोड कम करें।"
        ),
        TrainingMonth(
            monthNumber = 5,
            titleEn = "MOCK TEST",
            titleHi = "मॉक टेस्ट",
            phaseEn = "Days 121–150",
            phaseHi = "दिन 121–150",
            focusEn = listOf("Timed running simulations", "Strength & agility self-tests", "Weakness analysis with AI Coach", "Full written mock examinations"),
            focusHi = listOf("समयबद्ध दौड़ सिमुलेशन", "ताकत और चपलता सेल्फ-टेस्ट", "AI कोच से कमज़ोरियों का विश्लेषण", "पूर्ण लिखित मॉक परीक्षाएं"),
            runMultiplier = 1.3,
            restDaysPerWeek = 2,
            recoveryNoteEn = "Treat mock test days seriously and follow with full recovery day.",
            recoveryNoteHi = "मॉक टेस्ट के अगले दिन पूरा आराम और हल्की स्ट्रेचिंग करें।"
        ),
        TrainingMonth(
            monthNumber = 6,
            titleEn = "FINAL PREPARATION",
            titleHi = "अंतिम तैयारी",
            phaseEn = "Days 151–180",
            phaseHi = "दिन 151–180",
            focusEn = listOf("Smart taper & peak readiness", "Final document checklist review", "Light crisp stride sessions", "Mental calm & confidence revision"),
            focusHi = listOf("संतुलित टेपर और पीक तैयारी", "आधिकारिक दस्तावेज़ सूची की जांच", "हल्के और साफ स्ट्राइड सेशन", "मानसिक शांतता और रिवीजन"),
            runMultiplier = 1.0,
            restDaysPerWeek = 2,
            recoveryNoteEn = "Avoid heavy new exercises right before any official test.",
            recoveryNoteHi = "किसी भी आधिकारिक परीक्षा से पहले कोई नया भारी व्यायाम न करें।"
        )
    )

    val paramilitaryForces: List<ParamilitaryForceInfo> = listOf(
        ParamilitaryForceInfo(
            code = "CRPF",
            nameEn = "CRPF — Central Reserve Police Force",
            nameHi = "CRPF — केंद्रीय रिजर्व पुलिस बल",
            roleEn = "Internal security, disaster response, and law-and-order support across India.",
            roleHi = "देश भर में आंतरिक सुरक्षा, आपदा सहायता और कानून-व्यवस्था सहयोग।",
            prepFocusEn = "5 KM endurance base, upper-body conditioning, SSC GD syllabus (GK, Maths, Reasoning, Hindi/English).",
            prepFocusHi = "5 KM सहनशक्ति, ऊपरी शरीर फिटनेस, SSC GD पाठ्यक्रम।",
            officialUrl = "https://crpf.gov.in"
        ),
        ParamilitaryForceInfo(
            code = "BSF",
            nameEn = "BSF — Border Security Force",
            nameHi = "BSF — सीमा सुरक्षा बल",
            roleEn = "Guarding India's international borders with resilience and endurance.",
            roleHi = "भारत की अंतरराष्ट्रीय सीमाओं की रक्षा और सुरक्षा।",
            prepFocusEn = "Long steady aerobic endurance, leg strength, core stability, and written exam fundamentals.",
            prepFocusHi = "लंबी दौड़ की सहनशक्ति, पैरों की ताकत, कोर स्थिरता और लिखित परीक्षा।",
            officialUrl = "https://rectt.bsf.gov.in"
        ),
        ParamilitaryForceInfo(
            code = "CISF",
            nameEn = "CISF — Central Industrial Security Force",
            nameHi = "CISF — केंद्रीय औद्योगिक सुरक्षा बल",
            roleEn = "Security of airports, metros, ports, and critical infrastructure nationwide.",
            roleHi = "हवाई अड्डों, मेट्रो, बंदरगाहों और महत्वपूर्ण प्रतिष्ठानों की सुरक्षा।",
            prepFocusEn = "Balanced endurance, sprint readiness, alertness, and strong reasoning/maths speed.",
            prepFocusHi = "संतुलित सहनशक्ति, स्प्रिंट तैयारी, सतर्कता और रीजनिंग/गणित।",
            officialUrl = "https://cisfrectt.cisf.gov.in"
        ),
        ParamilitaryForceInfo(
            code = "ITBP",
            nameEn = "ITBP — Indo-Tibetan Border Police",
            nameHi = "ITBP — भारत-तिब्बत सीमा पुलिस",
            roleEn = "High-altitude border guarding across rugged Himalayan terrain.",
            roleHi = "हिमालय के ऊंचे और कठिन सीमा क्षेत्रों की सुरक्षा।",
            prepFocusEn = "Stamina, hill/incline walking, leg conditioning, breathing control, and general awareness.",
            prepFocusHi = "स्टैमिना, ऊंचाई व ढलान पर चलने का अभ्यास, सांस नियंत्रण और सामान्य ज्ञान।",
            officialUrl = "https://recruitment.itbpolice.nic.in"
        ),
        ParamilitaryForceInfo(
            code = "SSB",
            nameEn = "SSB — Sashastra Seema Bal",
            nameHi = "SSB — सशस्त्र सीमा बल",
            roleEn = "Border security along India-Nepal and India-Bhutan frontiers.",
            roleHi = "भारत-नेपाल और भारत-भूटान सीमा की सुरक्षा।",
            prepFocusEn = "Consistent running stamina, discipline, core conditioning, and SSC GD/Tradesman exam prep.",
            prepFocusHi = "लगातार रनिंग स्टैमिना, अनुशासन, कोर फिटनेस और लिखित परीक्षा तैयारी।",
            officialUrl = "https://ssbrectt.gov.in"
        )
    )

    val officialPortals: List<OfficialPortal> = listOf(
        OfficialPortal(
            force = "ARMY",
            nameEn = "Join Indian Army (Official)",
            nameHi = "जॉइन इंडियन आर्मी (आधिकारिक)",
            descriptionEn = "Verify Agniveer rallies, official eligibility, physical standards, CEE syllabus, and admit cards directly.",
            descriptionHi = "अग्निवीर रैली, पात्रता, शारीरिक मानक, पाठ्यक्रम और एडमिट कार्ड की आधिकारिक जानकारी।",
            url = "https://joinindianarmy.nic.in"
        ),
        OfficialPortal(
            force = "PARAMILITARY",
            nameEn = "Staff Selection Commission (SSC GD)",
            nameHi = "कर्मचारी चयन आयोग (SSC GD)",
            descriptionEn = "Official CAPF / Paramilitary Constable (GD) notifications, exam calendar, and syllabus updates.",
            descriptionHi = "CAPF और अर्धसैनिक बल भर्ती अधिसूचना, परीक्षा कैलेंडर और पाठ्यक्रम।",
            url = "https://ssc.gov.in"
        ),
        OfficialPortal(
            force = "BSF",
            nameEn = "BSF Recruitment Portal",
            nameHi = "BSF भर्ती पोर्टल",
            descriptionEn = "Official Border Security Force recruitment circulars, dates, and required documents.",
            descriptionHi = "BSF की आधिकारिक भर्ती सूचना, तिथियां और आवश्यक दस्तावेज़।",
            url = "https://rectt.bsf.gov.in"
        ),
        OfficialPortal(
            force = "CISF",
            nameEn = "CISF Recruitment Portal",
            nameHi = "CISF भर्ती पोर्टल",
            descriptionEn = "Official CISF vacancies, PET/PST instructions, and application links.",
            descriptionHi = "CISF रिक्तियां, PET/PST निर्देश और आधिकारिक आवेदन लिंक।",
            url = "https://cisfrectt.cisf.gov.in"
        ),
        OfficialPortal(
            force = "ITBP",
            nameEn = "ITBP Recruitment Portal",
            nameHi = "ITBP भर्ती पोर्टल",
            descriptionEn = "Official ITBP notices, medical guidelines, and verification updates.",
            descriptionHi = "ITBP सूचनाएं, मेडिकल दिशानिर्देश और सत्यापन अपडेट।",
            url = "https://recruitment.itbpolice.nic.in"
        ),
        OfficialPortal(
            force = "POLICE",
            nameEn = "State Police Portals (India)",
            nameHi = "राज्य पुलिस आधिकारिक पोर्टल",
            descriptionEn = "Visit your respective state police recruitment board (e.g., UPPRPB, CSBC, RPSC, MPESB, MahaPolice) for official PET and syllabus notifications.",
            descriptionHi = "आधिकारिक PET और पाठ्यक्रम हेतु अपने राज्य के पुलिस भर्ती बोर्ड की वेबसाइट देखें।",
            url = "https://www.india.gov.in/topics/defence-security/police"
        )
    )

    val subjects = listOf(
        "GK" to ("General Knowledge" to "सामान्य ज्ञान"),
        "CA" to ("Current Affairs" to "समसामयिकी"),
        "MATH" to ("Mathematics" to "गणित"),
        "REASONING" to ("Reasoning" to "तर्कशक्ति"),
        "SCIENCE" to ("General Science" to "सामान्य विज्ञान"),
        "HINDI" to ("Hindi" to "हिंदी"),
        "ENGLISH" to ("English" to "अंग्रेज़ी")
    )

    val defaultQuestions: List<QuizQuestionDoc> = listOf(
        QuizQuestionDoc(
            id = "q_gk_1", subject = "GK",
            questionEn = "Which is the highest civilian award in India?",
            questionHi = "भारत का सर्वोच्च नागरिक सम्मान कौन सा है?",
            optionsEn = listOf("Padma Vibhushan", "Bharat Ratna", "Padma Bhushan", "Ashoka Chakra"),
            optionsHi = listOf("पद्म विभूषण", "भारत रत्न", "पद्म भूषण", "अशोक चक्र"),
            correctIndex = 1,
            explanationEn = "Bharat Ratna is the highest civilian award of the Republic of India, instituted in 1954.",
            explanationHi = "भारत रत्न भारत का सर्वोच्च नागरिक सम्मान है, जिसकी शुरुआत 1954 में हुई।"
        ),
        QuizQuestionDoc(
            id = "q_gk_2", subject = "GK",
            questionEn = "Who wrote the Indian National Anthem 'Jana Gana Mana'?",
            questionHi = "भारत का राष्ट्रगान 'जन गण मन' किसने लिखा था?",
            optionsEn = listOf("Bankim Chandra Chatterjee", "Rabindranath Tagore", "Sarojini Naidu", "Subramania Bharati"),
            optionsHi = listOf("बंकिम चंद्र चटर्जी", "रवींद्रनाथ टैगोर", "सरोजिनी नायडू", "सुब्रमण्य भारती"),
            correctIndex = 1,
            explanationEn = "Rabindranath Tagore originally composed it in Bengali; it was adopted in 1950.",
            explanationHi = "रवींद्रनाथ टैगोर ने इसे बांग्ला में रचा था और 1950 में इसे अपनाया गया।"
        ),
        QuizQuestionDoc(
            id = "q_gk_3", subject = "GK",
            questionEn = "On which date is Indian Army Day celebrated every year?",
            questionHi = "भारत में प्रतिवर्ष थल सेना दिवस (Army Day) किस तिथि को मनाया जाता है?",
            optionsEn = listOf("8 October", "4 December", "15 January", "26 July"),
            optionsHi = listOf("8 अक्टूबर", "4 दिसंबर", "15 जनवरी", "26 जुलाई"),
            correctIndex = 2,
            explanationEn = "Army Day is observed on 15 January to honor Field Marshal K. M. Cariappa taking charge in 1949.",
            explanationHi = "15 जनवरी 1949 को फील्ड मार्शल के. एम. करियप्पा ने भारतीय सेना की कमान संभाली थी।"
        ),
        QuizQuestionDoc(
            id = "q_gk_4", subject = "GK",
            questionEn = "Which river is known as the longest river flowing entirely within India?",
            questionHi = "भारत की सबसे लंबी नदी कौन सी है?",
            optionsEn = listOf("Yamuna", "Ganga", "Godavari", "Narmada"),
            optionsHi = listOf("यमुना", "गंगा", "गोदावरी", "नर्मदा"),
            correctIndex = 1,
            explanationEn = "The Ganga is the longest river in India at approximately 2,525 km.",
            explanationHi = "गंगा भारत की सबसे लंबी नदी है जिसकी लंबाई लगभग 2,525 किमी है।"
        ),
        QuizQuestionDoc(
            id = "q_ca_1", subject = "CA",
            questionEn = "Which mission is India's human spaceflight programme led by ISRO?",
            questionHi = "ISRO का भारत का मानव अंतरिक्ष उड़ान मिशन कौन सा है?",
            optionsEn = listOf("Chandrayaan-3", "Aditya-L1", "Gaganyaan", "Mangalyaan"),
            optionsHi = listOf("चंद्रयान-3", "आदित्य-L1", "गगनयान", "मंगलयान"),
            correctIndex = 2,
            explanationEn = "Gaganyaan is India's indigenous crewed orbital spacecraft mission.",
            explanationHi = "गगनयान भारत का स्वदेशी मानव अंतरिक्ष उड़ान मिशन है।"
        ),
        QuizQuestionDoc(
            id = "q_ca_2", subject = "CA",
            questionEn = "What does UPI stand for in India's digital payment system?",
            questionHi = "भारत की डिजिटल भुगतान प्रणाली में UPI का पूरा नाम क्या है?",
            optionsEn = listOf("Unified Payments Interface", "Universal Payment Index", "Union Pay India", "Unified Portal Integration"),
            optionsHi = listOf("यूनिफाइड पेमेंट्स इंटरफेस", "यूनिवर्सल पेमेंट इंडेक्स", "यूनियन पे इंडिया", "यूनिफाइड पोर्टल इंटीग्रेशन"),
            correctIndex = 0,
            explanationEn = "UPI (Unified Payments Interface) is operated by NPCI for instant bank transfers.",
            explanationHi = "UPI (यूनिफाइड पेमेंट्स इंटरफेस) NPCI द्वारा संचालित त्वरित भुगतान प्रणाली है।"
        ),
        QuizQuestionDoc(
            id = "q_math_1", subject = "MATH",
            questionEn = "If a runner covers 1600 m in 5 min 20 sec, what is the average speed in m/s?",
            questionHi = "यदि एक धावक 1600 मीटर की दूरी 5 मिनट 20 सेकंड में तय करता है, तो औसत गति (m/s) क्या होगी?",
            optionsEn = listOf("4 m/s", "5 m/s", "6 m/s", "4.5 m/s"),
            optionsHi = listOf("4 m/s", "5 m/s", "6 m/s", "4.5 m/s"),
            correctIndex = 1,
            explanationEn = "5 min 20 sec = 320 seconds. Speed = 1600 / 320 = 5 m/s.",
            explanationHi = "5 मिनट 20 सेकंड = 320 सेकंड। गति = 1600 / 320 = 5 मीटर/सेकंड।"
        ),
        QuizQuestionDoc(
            id = "q_math_2", subject = "MATH",
            questionEn = "What is 15% of 400?",
            questionHi = "400 का 15% कितना होता है?",
            optionsEn = listOf("45", "50", "60", "75"),
            optionsHi = listOf("45", "50", "60", "75"),
            correctIndex = 2,
            explanationEn = "(15 / 100) × 400 = 15 × 4 = 60.",
            explanationHi = "(15 / 100) × 400 = 15 × 4 = 60।"
        ),
        QuizQuestionDoc(
            id = "q_math_3", subject = "MATH",
            questionEn = "The average of 10, 20, 30, 40, and 50 is:",
            questionHi = "10, 20, 30, 40 और 50 का औसत क्या होगा?",
            optionsEn = listOf("25", "30", "35", "28"),
            optionsHi = listOf("25", "30", "35", "28"),
            correctIndex = 1,
            explanationEn = "Sum = 150. Divide by 5 values = 30.",
            explanationHi = "कुल योग = 150। 5 संख्याओं से भाग देने पर = 30।"
        ),
        QuizQuestionDoc(
            id = "q_math_4", subject = "MATH",
            questionEn = "A train travels 240 km in 4 hours. What is its speed?",
            questionHi = "एक ट्रेन 4 घंटे में 240 किमी चलती है। उसकी गति क्या है?",
            optionsEn = listOf("50 km/h", "60 km/h", "65 km/h", "70 km/h"),
            optionsHi = listOf("50 km/h", "60 km/h", "65 km/h", "70 km/h"),
            correctIndex = 1,
            explanationEn = "Speed = Distance / Time = 240 / 4 = 60 km/h.",
            explanationHi = "गति = दूरी / समय = 240 / 4 = 60 किमी/घंटा।"
        ),
        QuizQuestionDoc(
            id = "q_reason_1", subject = "REASONING",
            questionEn = "Find the next number in the series: 2, 6, 12, 20, 30, ?",
            questionHi = "श्रृंखला में अगली संख्या बताइए: 2, 6, 12, 20, 30, ?",
            optionsEn = listOf("38", "40", "42", "44"),
            optionsHi = listOf("38", "40", "42", "44"),
            correctIndex = 2,
            explanationEn = "Differences are +4, +6, +8, +10, so next is +12 → 30 + 12 = 42.",
            explanationHi = "अंतर +4, +6, +8, +10 है, इसलिए अगला अंतर +12 → 30 + 12 = 42।"
        ),
        QuizQuestionDoc(
            id = "q_reason_2", subject = "REASONING",
            questionEn = "If A=1, B=2, ..., then what is the sum for the word 'CAT'?",
            questionHi = "यदि A=1, B=2, ..., तो 'CAT' का योग क्या होगा?",
            optionsEn = listOf("22", "24", "26", "28"),
            optionsHi = listOf("22", "24", "26", "28"),
            correctIndex = 1,
            explanationEn = "C(3) + A(1) + T(20) = 24.",
            explanationHi = "C(3) + A(1) + T(20) = 24।"
        ),
        QuizQuestionDoc(
            id = "q_reason_3", subject = "REASONING",
            questionEn = "Find the odd one out:",
            questionHi = "इनमें से विषम शब्द चुनिए:",
            optionsEn = listOf("January", "March", "May", "April"),
            optionsHi = listOf("जनवरी", "मार्च", "मई", "अप्रैल"),
            correctIndex = 3,
            explanationEn = "April has 30 days whereas January, March, and May have 31 days.",
            explanationHi = "अप्रैल में 30 दिन होते हैं जबकि अन्य तीनों में 31 दिन होते हैं।"
        ),
        QuizQuestionDoc(
            id = "q_sci_1", subject = "SCIENCE",
            questionEn = "Which vitamin is synthesized in the human skin upon exposure to sunlight?",
            questionHi = "सूर्य के प्रकाश से मानव त्वचा में कौन सा विटामिन बनता है?",
            optionsEn = listOf("Vitamin A", "Vitamin B12", "Vitamin C", "Vitamin D"),
            optionsHi = listOf("विटामिन A", "विटामिन B12", "विटामिन C", "विटामिन D"),
            correctIndex = 3,
            explanationEn = "Vitamin D supports calcium absorption and bone strength.",
            explanationHi = "विटामिन D कैल्शियम अवशोषण और हड्डियों की मज़बूती के लिए ज़रूरी है।"
        ),
        QuizQuestionDoc(
            id = "q_sci_2", subject = "SCIENCE",
            questionEn = "What is the SI unit of Force?",
            questionHi = "बल (Force) का SI मात्रक क्या है?",
            optionsEn = listOf("Joule", "Newton", "Watt", "Pascal"),
            optionsHi = listOf("जूल", "न्यूटन", "वॉट", "पास्कल"),
            correctIndex = 1,
            explanationEn = "Force is measured in Newtons (N), defined as kg·m/s².",
            explanationHi = "बल का SI मात्रक न्यूटन (N) है।"
        ),
        QuizQuestionDoc(
            id = "q_sci_3", subject = "SCIENCE",
            questionEn = "Which gas makes up approximately 78% of Earth's atmosphere?",
            questionHi = "पृथ्वी के वायुमंडल में लगभग 78% कौन सी गैस होती है?",
            optionsEn = listOf("Oxygen", "Carbon Dioxide", "Nitrogen", "Argon"),
            optionsHi = listOf("ऑक्सीजन", "कार्बन डाइऑक्साइड", "नाइट्रोजन", "आर्गन"),
            correctIndex = 2,
            explanationEn = "Nitrogen accounts for ~78% and Oxygen ~21% of dry air.",
            explanationHi = "वायुमंडल में नाइट्रोजन ~78% और ऑक्सीजन ~21% होती है।"
        ),
        QuizQuestionDoc(
            id = "q_hi_1", subject = "HINDI",
            questionEn = "Which is the correct synonym of 'वीर' (Brave)?",
            questionHi = "'वीर' शब्द का सही पर्यायवाची क्या है?",
            optionsEn = listOf("कायर", "शूर", "कमज़ोर", "डरपोक"),
            optionsHi = listOf("कायर", "शूर", "कमज़ोर", "डरपोक"),
            correctIndex = 1,
            explanationEn = "'शूर' and 'साहसी' are synonyms of 'वीर'.",
            explanationHi = "'शूर', 'साहसी', 'पराक्रमी' शब्द 'वीर' के पर्यायवाची हैं।"
        ),
        QuizQuestionDoc(
            id = "q_hi_2", subject = "HINDI",
            questionEn = "What is the antonym of 'अनुशासन' (Discipline)?",
            questionHi = "'अनुशासन' का विलोम शब्द क्या है?",
            optionsEn = listOf("नियम", "संयम", "अनुशासनहीनता", "सदाचार"),
            optionsHi = listOf("नियम", "संयम", "अनुशासनहीनता", "सदाचार"),
            correctIndex = 2,
            explanationEn = "'अनुशासनहीनता' means lack of discipline.",
            explanationHi = "'अनुशासन' का सही विलोम 'अनुशासनहीनता' है।"
        ),
        QuizQuestionDoc(
            id = "q_en_1", subject = "ENGLISH",
            questionEn = "Choose the correct synonym of 'DETERMINED':",
            questionHi = "'DETERMINED' शब्द का सही समानार्थी चुनें:",
            optionsEn = listOf("Hesitant", "Resolute", "Careless", "Weak"),
            optionsHi = listOf("Hesitant", "Resolute", "Careless", "Weak"),
            correctIndex = 1,
            explanationEn = "'Resolute' means firmly determined and unwavering.",
            explanationHi = "'Resolute' का अर्थ दृढ़ निश्चयी होता है।"
        ),
        QuizQuestionDoc(
            id = "q_en_2", subject = "ENGLISH",
            questionEn = "Fill in the blank: He has been training _____ 5:00 AM.",
            questionHi = "रिक्त स्थान भरें: He has been training _____ 5:00 AM.",
            optionsEn = listOf("for", "since", "from", "at"),
            optionsHi = listOf("for", "since", "from", "at"),
            correctIndex = 1,
            explanationEn = "Use 'since' with a specific starting point in time (5:00 AM).",
            explanationHi = "निश्चित समय बिंदु (5:00 AM) के लिए 'since' का प्रयोग होता है।"
        )
    )
}
