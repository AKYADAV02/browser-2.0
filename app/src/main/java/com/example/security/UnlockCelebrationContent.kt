package com.example.security

import android.content.Context
import android.content.SharedPreferences
import java.util.Calendar
import java.util.TimeZone
import kotlin.random.Random

/**
 * Holds the user's exact flash messages and generates unlimited, non-repeating procedural
 * heart-and-flower animation seeds & choreographies.
 */
object UnlockFlashMessages {
  val goodMorningMessages: List<String> =
    listOf(
      "Good morning, my prettiest girl! 🥹❤️",
      "Wake up, sleepyhead, your favourite person misses you! 😚💕",
      "Good morning, my little sunshine! ☀️",
      "Rise and shine, my beautiful princess! 👑",
      "I hope your morning is as sweet as your smile! 🌷",
      "Good morning, my favourite notification! 💌",
      "Sending a thousand kisses to my baby girl! 💋",
      "Wake up, my little bundle of happiness! 🧸",
      "Good morning to the cutest girl in my universe! 🌎❤️",
      "I hope you woke up smiling, my sweetheart! 🥰",
      "Good morning, my beautiful angel! 😇",
      "Another morning to love my favourite human! 💗",
      "Sending you the warmest hugs, my baby! 🫂",
      "Good morning, my adorable little cupcake! 🧁",
      "May your day be as lovely as you are! 🌸",
      "Wake up, gorgeous, the world needs your smile! 😍",
      "Good morning to my sweetest blessing! ❤️",
      "I wish I could give you a morning cuddle right now! 🤗",
      "Have the happiest morning, my pretty girl! 🎀",
      "Good morning, my forever favourite person! 🥹",
      "Good morning, my love, you're always my first thought! ❤️",
      "Every sunrise makes me grateful to have you! 🌅",
      "I wish I could wake up beside you every single day! 🫂",
      "You're the girl I'll choose in every lifetime! ♾️",
      "My mornings are beautiful because you exist! 💗",
      "Even the brightest sunrise can't match your beauty! ☀️",
      "I woke up smiling because my heart belongs to you! 🥹",
      "Good morning, sweetheart, you're my favourite part of life! 😘",
      "My only morning wish is to wake up next to you! 💋",
      "Another beautiful morning, another reason to love you! ❤️",
      "You're my today, my tomorrow and my forever! ♾️",
      "Good morning to the love of my life! 💍",
      "My heart whispers your name every morning! 💓",
      "I don't need sunshine when I have your love! ☀️",
      "Every morning feels special because you're mine! 🧿",
      "I hope life loves you as beautifully as I do! 🌹",
      "You're the sweetest beginning to every day! 💕",
      "I wish my arms could be your first morning hug! 🫂",
      "Loving you is my favourite daily routine! 😚",
      "Good morning to my once-in-a-lifetime love! ❤️",
      "Good morning, gorgeous, did you dream about me? 😏",
      "Wake up, beautiful, your boyfriend needs his daily dose of kisses! 💋",
      "Good morning, pretty face, you're making the sun jealous! ☀️",
      "I wish I could steal a morning kiss from you! 😘",
      "Warning: Your smile is dangerously addictive! 😍",
      "Good morning, miss beautiful, stop looking cute in my dreams! 🥵",
      "Did the sun rise or did you just open your eyes? 😉",
      "Wake up, gorgeous, someone is desperately missing you! ❤️",
      "Can I be your first kiss of the day, baby? 💋",
      "Your beauty deserves its own sunrise! 🌅",
      "Coffee is optional, your kisses are essential! ☕💋",
      "Good morning, troublemaker, I dreamt about you again! 😏",
      "I need two things this morning: you and your hugs! 🥹",
      "You're my favourite distraction, even before breakfast! 😂",
      "Good morning, gorgeous, you're illegally attractive! 🚨",
      "I wish my alarm sounded like your sweet voice! 🫠",
      "Even my pillow is jealous of how much I miss you! 😂",
      "Good morning, my favourite distraction! 😘",
      "Can I exchange this good morning text for a real hug? 🫂",
      "You're the reason I check my phone with a smile! 📱❤️",
      "Good morning, my babyboo! 🥺💕",
      "Wake up, my little princess! 👑❤️",
      "Good morning, my teddy bear! 🧸",
      "Rise and shine, my cupcake! 🧁😘",
      "Good morning, my sweet little darling! 💗",
      "Wake up, my adorable bunny! 🐰",
      "Good morning, my moonlight! 🌙❤️",
      "Sending kisses to my beautiful doll! 💋",
      "Good morning, my chocolate girl! 🍫",
      "Wake up, my little munchkin! 🥰",
      "Good morning, my angel baby! 😇💕",
      "Hello, my sweet strawberry! 🍓",
      "Good morning, my heartbeat! 💓",
      "Wake up, my pretty little girl! 🎀",
      "Good morning, my honey bunny! 🐰🍯",
      "Sending sunshine to my beautiful butterfly! 🦋",
      "Good morning, my jaan—my favourite person! ❤️",
      "Wake up, my little sunshine! ☀️",
      "Good morning, my sweetest girlie! 🎀",
      "Sending unlimited cuddles to my baby girl! 🫂",
      "May the first sunshine of the day bring a smile to your face! 🌅",
      "The flowers look beautiful, but nothing compares to you! 🌹",
      "Every morning feels like a dream when I think of you! 💗",
      "The world becomes brighter whenever you smile! ☀️",
      "You're the prettiest chapter of my favourite story! 📖",
      "My mornings begin with thoughts of you and end with dreams of you! 🥹",
      "I wish the morning breeze could carry my hugs to you! 🌸",
      "Your smile is my favourite kind of sunrise! 🌅",
      "Every sunrise brings another beautiful reason to love you! ❤️",
      "You're the poetry my heart never gets tired of writing! ✍️",
      "You're the sweetest dream I never want to wake up from! 💕",
      "May your morning bloom with happiness and endless love! 🌷",
      "Your eyes are prettier than a thousand stars! ✨",
      "You're my favourite kind of magic! 🪄",
      "My world feels like spring because you're in it! 🌻",
      "Even the morning sky wishes it could look as beautiful as you! ☁️",
      "You're the melody my heart wakes up singing! 🎶",
      "Every little sunrise reminds me of your beautiful smile! 🌞",
      "You're my favourite dream turned into reality! ❤️",
      "Good morning to the most beautiful thought in my mind! 🌹",
      "Good morning, baby, miles apart but always close to my heart! ❤️",
      "I wish distance didn't exist so I could hug you right now! 🫂",
      "Sending you a virtual morning kiss until I can give you a real one! 💋",
      "Different mornings, same love, forever us! ♾️",
      "Good morning, my faraway sunshine! ☀️",
      "My heart wakes up next to yours, even from miles away! 💗",
      "Counting the mornings until I can wake up beside you! 🥹",
      "Imagine me holding you tightly while you read this! 🤗",
      "Distance can't stop me from wishing you the sweetest morning! 🌸",
      "My first thought travels straight to you every morning! 💌",
      "I hope this message makes you feel my warmest hug! 🫂",
      "One day, we won't need good morning texts because I'll be right beside you! ❤️",
      "Sending kisses across every mile between us! 😘",
      "Even the distance feels smaller when I think about you! 🥺",
      "Wake up knowing someone miles away loves you endlessly! 💕",
      "Good morning, my favourite person in another place! 🌍",
      "One day, I'll replace these texts with morning cuddles! 🧸",
      "I miss your sleepy face more than words can explain! 😚",
      "Our love has no distance, only beautiful tomorrows! ♾️",
      "Good morning, baby, save me a little space in your dreams! 💗",
      "Good morning, lazy panda, the bed isn't going anywhere! 🐼😂",
      "Wake up, sleepyhead, even the sun is waiting for you! ☀️🤣",
      "Good morning, sleeping beauty, your prince is waiting! 👑",
      "Please wake up, my phone misses your notifications! 📱💕",
      "Stop giving your pillow all the attention, baby! 😂",
      "Good morning, my professional overthinker! 🤭❤️",
      "The sun is awake, now it's your turn, princess! ☀️",
      "Wake up, sleepy queen, your kingdom needs you! 👑",
      "Good morning, don't forget to be cute and annoying today! 😂",
      "Baby, even your alarm has given up on you! 🤣",
      "I hope you dreamt about me and not about food! 😂",
      "Alert: Your boyfriend is missing you badly! 🚨",
      "Wake up, beautiful, your daily dose of my love is here! 💌",
      "Please approve my request for one morning kiss! 😘",
      "Your pillow called, it wants a break from you! 😂",
      "Good morning, my favourite drama queen! 🎭❤️",
      "Wake up or I'll start appearing in your dreams! 😜",
      "New day, same boyfriend, unlimited love and nonsense! 😂❤️",
      "Good morning, baby, don't forget your daily dose of cuteness! 🥰",
      "Rise and shine, my favourite little troublemaker! 😈💕",
      "Good morning, my girl, I'm yours today and every day! ❤️",
      "Your silly boyfriend is already missing you! 🥹",
      "Good morning to the only girl I'd happily annoy forever! 😂💕",
      "I hope you wake up feeling like the most loved girl ever! 😘",
      "Just a reminder that you're my favourite person, always! 🫶",
      "Good morning, my queen, your king misses you! 👑",
      "I wish I could kiss your forehead and whisper good morning! 💋",
      "Every day with you is my favourite chapter! 📖❤️",
      "Good morning, my girl, you're my sweetest addiction! 🥰",
      "I fell asleep thinking of you and woke up doing the same! 💗",
      "You're not just my girlfriend, you're my favourite feeling! 🥹",
      "Good morning, baby, you're my favourite habit! ❤️",
      "There's a boy smiling right now just because of you! 😚",
      "One message, one smile, one girl, my whole world! 🌍💕",
      "Good morning, baby, I love being your person! 🫂",
      "My favourite part of every day is knowing I have you! 💓",
      "I hope your morning is filled with all the love you give me! 🌹",
      "Good morning, sweetheart, I'm sending you all my love! 💌",
      "No matter how many mornings pass, I'll never stop choosing you! ♾️",
      "Good morning, my forever girl, I love you more than yesterday! ❤️🧿",
      "May your coffee be strong and your worries be weak! ☕❤️",
      "A new sunrise, a new chapter, and the same beautiful you! 🌅",
      "I hope today surprises you with something wonderful! 🎁",
      "Let your smile be the prettiest thing about today! 🌸",
      "Make today your favourite little adventure, sweetheart! 🦋",
      "May happiness find you in the smallest moments! 💗",
      "Another day to laugh, dream and fall in love again! 🥰",
      "I hope the universe is extra kind to you today! ✨",
      "Start your day knowing you're someone's whole world! 🌍",
      "May your morning bloom with a thousand little joys! 🌷",
      "Today is lucky because it gets to have you in it! ❤️",
      "Sending positive vibes and unlimited love your way! 🌈",
      "May your smile outshine every cloud today! ☀️",
      "Create beautiful memories worth smiling about today! 🫶",
      "I hope your day feels like the warmest hug! 🤗",
      "May every step today bring you closer to your dreams! 🌻",
      "A little sunshine, a little love, and a lot of you! 💕",
      "Let today be as lovely as your beautiful heart! 🤍",
      "Keep spreading your magic, my beautiful girl! ✨",
      "May today give you unexpected reasons to smile! 🌸",
    )

  val messages: List<String> =
    listOf(
      "Welcome to our little universe, beautiful \uD83C\uDF19",
      "Hey, my girl! Your special space is waiting for you \uD83D\uDC97",
      "Welcome back to our love theory \u2728",
      "Your favourite little universe welcomes you \uD83C\uDF37",
      "Another visit from my favourite human \uD83D\uDC95",
      "Welcome to the place where everything feels like you \uD83C\uDF38",
      "Hey, cutie! Your happiness looks good here \uD83C\uDF80",
      "This little space gets prettier whenever you enter \u2728",
      "Welcome to your own little world, sweetheart \uD83D\uDC96",
      "The universe feels a little brighter today because of you \uD83C\uDF1F",
      "Your entry makes this place special, my baby \uD83E\uDDF8",
      "Welcome to our tiny world of endless smiles \uD83D\uDC97",
      "Welcome to the sweetest corner of the internet \uD83C\uDF53",
      "Your presence is the prettiest part of this place \uD83E\uDD8B",
      "Welcome to our own little galaxy, my girl \uD83C\uDF0C",
      "Your happiness belongs in every corner here \uD83C\uDF37",
      "Hello, sunshine! Your little world awaits \u2600\uFE0F",
      "Step inside, princess. Everything here is sprinkled with love \uD83D\uDC51",
      "Welcome home, sweetheart. You're the magic here \u2728",
      "This little space will always have a place for you \uD83D\uDC97",
      "You're a beautiful part of my favourite memories \uD83C\uDF37",
      "My girl, keep being the wonderful person you are \uD83E\uDD8B",
      "I hope you always see yourself as beautifully as I do \u2728",
      "You deserve a lifetime of little happy moments \uD83D\uDC95",
      "My princess, may your dreams always find their way to you \uD83D\uDC51",
      "You're more than a pretty face; you're a beautiful story \uD83D\uDCD6",
      "Never forget that your presence matters \uD83D\uDC96",
      "My sweetheart, the world is lucky to have you \uD83C\uDF38",
      "Keep smiling, because it looks wonderful on you \u2600\uFE0F",
      "You're one of life's sweetest little surprises \uD83C\uDF80",
      "I hope you never run out of reasons to feel beautiful \uD83C\uDF39",
      "My baby, always remember how special you are \uD83E\uDDF8",
      "You make this little universe worth visiting \uD83C\uDF0C",
      "May every new chapter bring you something lovely \uD83D\uDCDA",
      "You're a favourite thought that never gets old \uD83D\uDC8C",
      "Here's to more smiles, more memories, and more us \uD83E\uDEF6",
      "Whatever today brings, don't forget how amazing you are \uD83C\uDF37",
      "This little world is always happier with you in it \uD83D\uDC97",
      "And finally, a reminder: you're my favourite kind of beautiful \u2764\uFE0F",
      "Soft skies, pretty thoughts, and a beautiful you \u2601\uFE0F",
      "You're a little bit of poetry in a busy world \uD83C\uDF37",
      "Some moments feel like a warm cup of happiness \u2615",
      "Keep your heart soft and your dreams big \uD83C\uDF19",
      "You're a pastel dream in a colourful world \uD83C\uDFA8",
      "A little sunshine looks lovely on you \u2600\uFE0F",
      "May your life always have beautiful little details \uD83C\uDF38",
      "You're the calm in a thousand busy thoughts \uD83E\uDD8B",
      "Pretty skies and prettier smiles, just like yours \uD83C\uDF05",
      "Let life surprise you with something beautiful today \u2728",
      "You're a lovely thought on an ordinary day \uD83D\uDC97",
      "A little magic looks good on you, sweetheart \uD83E\uDE84",
      "You belong among beautiful things and happy moments \uD83C\uDF3C",
      "Keep collecting moments that feel like sunshine \uD83D\uDCF8",
      "Your soul has its own lovely aesthetic \uD83C\uDF37",
      "Even the quietest moments can be beautiful \u2601\uFE0F",
      "You're a little daydream walking through reality \uD83C\uDF19",
      "May your heart always find reasons to bloom \uD83C\uDF3A",
      "You make the ordinary feel like a soft dream \uD83D\uDC95",
      "Let your smile be today's favourite colour \uD83C\uDF80",
      "You're a beautiful kind of unexpected \uD83C\uDF1F",
      "A little softness for the sweetest soul \uD83E\uDDF8",
      "Keep blooming at your own pace, my girl \uD83C\uDF31",
      "You make life feel like a pretty little movie \uD83C\uDFAC",
      "The world has its sunsets, and I have your smile \uD83C\uDF05",
      "A beautiful heart in a beautiful little world \uD83D\uDC96",
      "May your days be filled with gentle happiness \uD83E\uDD8B",
      "You're made of little things that make life lovely \uD83C\uDF38",
      "Stay golden, sweetheart \u2728",
      "Just a little reminder to enjoy your beautiful existence \uD83C\uDF37",
      "Warning: an adorable girl has entered the website \uD83D\uDEA8",
      "Hey, cutie! Stop being this cute for a second \uD83E\uDDF8",
      "Today's mission: smile at least once for me \uD83D\uDE1A",
      "Your cuteness levels are officially out of control \uD83C\uDF80",
      "Excuse me, princess, who gave you permission to be this adorable? \uD83D\uDC51",
      "A tiny hello to my favourite troublemaker \uD83D\uDE1C",
      "You owe the world one of your pretty smiles today \uD83C\uDF38",
      "Just checking if the cutest girl is online \uD83D\uDC97",
      "Alert: my girl is stealing all the attention again \u2728",
      "If cuteness were a subject, you'd top the class \uD83D\uDCDA",
      "Hey, baby! Don't forget to be fabulous today \uD83D\uDC85",
      "Someone tell the flowers to step up their game \uD83C\uDF37",
      "Your smile has officially won today's award \uD83C\uDFC6",
      "This website is 99% cute because of you \uD83C\uDF80",
      "My princess, your cuteness needs a warning label \uD83D\uDE02",
      "A little virtual hug for the cutest human \uD83E\uDEC2",
      "Did someone order extra sweetness? Because you're here \uD83C\uDF53",
      "You're the reason this website needs a cuteness limit \uD83D\uDC95",
      "Hey, sleepyhead! Hope your day is lovely \u2601\uFE0F",
      "Keep smiling, troublemaker. It suits you \uD83D\uDE1A",
      "The cutie department called. They want you back \uD83C\uDF80",
      "My girl, you're illegally adorable \uD83D\uDEA8",
      "You're sweeter than your favourite dessert \uD83C\uDF70",
      "Just a reminder that you're someone's favourite plot twist \uD83C\uDFAC",
      "Princess detected. Let the royal treatment begin \uD83D\uDC51",
      "Your smile deserves unlimited screen time \uD83D\uDCF8",
      "You're cute enough to make Mondays look better \u2600\uFE0F",
      "Hey, pretty girl! Don't forget who's the main character \uD83D\uDC85",
      "Sending a little happiness straight to your screen \uD83D\uDC8C",
      "Congratulations! You've officially made this place cuter \uD83E\uDDF8",
      "Welcome to our little love theory \uD83D\uDC8C",
      "Two hearts, one beautiful little universe \uD83C\uDF19",
      "Maybe our story is my favourite kind of coincidence \u2728",
      "Our own little world, with its own kind of magic \uD83D\uDC97",
      "If love had a favourite place, this would be it \uD83E\uDD8B",
      "You're my favourite part of this beautiful equation \uD83D\uDC95",
      "One little universe, two people, countless memories \uD83C\uDF0C",
      "Our story deserves all the pretty chapters \uD83D\uDCD6",
      "Welcome to the place where our little moments live \uD83C\uDF37",
      "Some equations are better when solved together \uD83D\uDCAB",
      "You're the sweetest constant in my favourite theory \uD83D\uDC96",
      "Every little memory adds another star to our universe \uD83C\uDF1F",
      "This is where our forever gets its little moments \uD83D\uDC8C",
      "Our love story has its own beautiful language \uD83E\uDEF6",
      "A little space for a very special kind of love \uD83C\uDF38",
      "Maybe the universe knew what it was doing \uD83C\uDF19",
      "You're my favourite plot twist, my girl \uD83C\uDFAC",
      "Our little world looks good on us \uD83D\uDC97",
      "Love, laughter, and a little bit of madness \uD83D\uDE1A",
      "Here's to all the beautiful chapters yet to come \uD83E\uDD42",
      "Our story doesn't need to be perfect to be beautiful \uD83C\uDF37",
      "You and me make a lovely little theory \u2728",
      "Every visit here adds another memory to our story \uD83D\uDC95",
      "A tiny universe with a whole lot of love \uD83C\uDF0C",
      "Our favourite place is somewhere between your smile and mine \uD83D\uDC96",
      "You're a beautiful part of my life's little adventure \uD83E\uDD8B",
      "This is our corner of the universe, sweetheart \uD83C\uDF19",
      "One story, two hearts, endless little moments \uD83D\uDC8C",
      "The best things are often written together \uD83D\uDCD6",
      "Welcome back to our forever-in-the-making \uD83D\uDC97",
      "Surprise! Someone thinks you're absolutely wonderful \uD83D\uDC97",
      "Today's random compliment: you're a masterpiece \uD83C\uDF37",
      "Just a little happiness delivery for my girl \uD83C\uDF81",
      "No special occasion. You're simply worth celebrating \uD83E\uDD42",
      "A random reminder that you're pretty amazing \u2728",
      "Guess what? You're still my favourite girl \uD83D\uDC95",
      "Here's a little smile, just because you deserve one \uD83D\uDE0A",
      "If this message made you smile, mission accomplished \uD83C\uDF80",
      "A tiny surprise for a very special person \uD83E\uDDF8",
      "You just unlocked today's dose of appreciation \uD83D\uDD13",
      "Your smile is today's unexpected highlight \u2600\uFE0F",
      "A little compliment found its way to you \uD83D\uDC8C",
      "This message has one purpose: make you smile \uD83D\uDC97",
      "You're doing a lovely job at being you \uD83C\uDF38",
      "Just passing by to admire your existence \uD83E\uDD8B",
      "A little sparkle for your already sparkling day \uD83C\uDF1F",
      "You deserve random flowers and unexpected compliments \uD83C\uDF39",
      "Today's secret: you're someone's favourite thought \uD83D\uDC95",
      "This corner of the internet is cheering for you \uD83C\uDF89",
      "Your daily reminder to feel fabulous, princess \uD83D\uDC51",
      "Sending you a little imaginary bouquet \uD83D\uDC90",
      "This is your official permission to feel extra pretty today \uD83D\uDC85",
      "Something beautiful just happened: you opened this page \u2728",
      "A random thought: you're genuinely lovely \uD83C\uDF37",
      "Here's a tiny reminder that you're appreciated \uD83D\uDC96",
      "You make surprises look even sweeter \uD83C\uDF80",
      "A little virtual kiss for my favourite human \uD83D\uDE18",
      "Today's forecast: 100% chance of you being adorable \u2600\uFE0F",
      "You deserve a little extra happiness today \uD83C\uDF53",
      "Surprise completed. Now keep smiling, beautiful \uD83E\uDEF6",
      "I know you're looking beautiful today, as always \uD83C\uDF37",
      "Somehow, you get prettier every single day \u2728",
      "That smile of yours deserves its own spotlight \u2600\uFE0F",
      "Hey, gorgeous! The world looks better with you in it \uD83C\uDF38",
      "My princess, elegance looks natural on you \uD83D\uDC51",
      "You have the kind of beauty that stays in someone's mind \uD83E\uDD8B",
      "Even the prettiest flowers have competition when you're around \uD83C\uDF39",
      "Your smile is honestly a masterpiece \uD83D\uDC95",
      "Cutie, you make ordinary moments look beautiful \uD83C\uDF80",
      "You don't need a special occasion to look stunning \u2728",
      "My sweetheart, your beauty has its own kind of magic \uD83C\uDF19",
      "You have a glow that no filter can recreate \uD83C\uDF1F",
      "Just a reminder: you're ridiculously beautiful \uD83E\uDEF6",
      "My baby, you make the word beautiful feel incomplete \uD83C\uDF37",
      "Your eyes deserve a thousand compliments \uD83D\uDC40",
      "There's something special about the way you smile \uD83C\uDF38",
      "You look like a lovely thought turned into reality \uD83D\uDC97",
      "The prettiest view is still you, my girl \uD83E\uDD8B",
      "Beauty really found its favourite person in you \uD83D\uDC95",
      "You are a whole aesthetic, sweetheart \uD83C\uDF80",
      "Your smile could make a cloudy day brighter \u2601\uFE0F",
      "You have that effortlessly lovely kind of beauty \uD83C\uDF3C",
      "Never underestimate how lovely you are, cutie \uD83C\uDF37",
      "Life feels a little sweeter with you in it \uD83D\uDC95",
      "You're one of my favourite parts of every day \uD83C\uDF38",
      "My girl, you make ordinary things feel special \u2728",
      "Some people are just impossible not to adore \uD83E\uDEF6",
      "You're a beautiful part of my world, sweetheart \uD83C\uDF37",
      "I hope today treats you as kindly as you deserve \u2600\uFE0F",
      "You bring a lovely kind of happiness with you \uD83D\uDC97",
      "My baby, you're a favourite thought of mine \uD83E\uDDF8",
      "The little things about you mean a lot \uD83C\uDF3C",
      "You're a lovely reason to believe in magic \u2728",
      "I'm glad our stories crossed paths \uD83D\uDC8C",
      "You make my world feel a little more colourful \uD83C\uDFA8",
      "My princess, keep being your wonderful self \uD83D\uDC51",
      "You're appreciated more than words can explain \uD83D\uDC96",
      "Your happiness is always worth celebrating \uD83C\uDF80",
      "You have a special place in my little universe \uD83C\uDF19",
      "I'm lucky to know the person behind that pretty smile \uD83C\uDF39",
      "You're a lovely chapter in my favourite story \uD83D\uDCD6",
      "A little reminder that you're truly special, my girl \uD83D\uDC95",
      "You make the simplest moments worth remembering \uD83E\uDD8B",
      "Your presence is a gift in itself \uD83C\uDF81",
      "There's always something lovely about you \uD83C\uDF37",
      "You deserve all the soft and beautiful things in life \u2601\uFE0F",
      "My sweetheart, never forget how wonderful you are \uD83D\uDC97",
      "You're a favourite kind of happiness \u2728",
      "The world is better with your little sparkle in it \uD83C\uDF1F",
      "You're special without even trying \uD83D\uDC96",
      "Keep shining in your own beautiful way \u2600\uFE0F",
      "You're a lovely reason behind many smiles \uD83E\uDEF6",
      "Are you always this pretty, or is today special? \uD83D\uDE0F",
      "My girl, you're making it difficult to focus \uD83D\uDC97",
      "If looks could distract, you'd be a professional \uD83C\uDF39",
      "That smile should come with a warning label \uD83D\uDE09",
      "You're dangerously good at looking adorable \uD83C\uDF80",
      "Excuse me, gorgeous. You stole the spotlight again \u2728",
      "My princess, even the stars are taking notes \uD83D\uDC51",
      "I think your mirror has the best view in the world \uD83D\uDE1A",
      "You're proof that perfection has a playful side \uD83D\uDC95",
      "Stop being so charming. It's unfair to everyone else \uD83D\uDE0C",
      "My sweetheart, you're a beautiful distraction \uD83C\uDF37",
      "I hope you know how effortlessly attractive you are \uD83E\uDD8B",
      "That pretty face deserves a little extra attention \uD83D\uDC96",
      "You're making butterflies look like amateurs \uD83E\uDD8B",
      "One smile from you and the whole mood changes \uD83D\uDE18",
      "I was going to say something clever, but you're distracting \uD83D\uDC97",
      "My baby, you're a whole different level of gorgeous \uD83C\uDF39",
      "You make flirting feel like an art form \uD83C\uDFA8",
      "Is it your smile or your charm? I can't decide \uD83D\uDE09",
      "You're looking like someone's favourite daydream \u2601\uFE0F",
      "My girl, you really know how to steal attention \uD83D\uDC95",
      "You're the reason compliments never run out \u2728",
      "Pretty sure the word gorgeous was invented for you \uD83C\uDF37",
      "Your charm deserves a standing ovation \uD83D\uDC4F",
      "A little too pretty to be this effortlessly cool \uD83D\uDE0E",
      "You're my favourite kind of distraction, cutie \uD83D\uDC97",
      "If elegance had a face, it might look like yours \uD83D\uDC51",
      "That smile is doing some serious damage to my concentration \uD83D\uDE1A",
      "You're giving main-character energy again \uD83C\uDFAC",
      "I must say, being this gorgeous looks good on you \uD83D\uDC96",
    )
}

data class UnlockAnimationSpec(
  val choreographyIndex: Int,
  val seed: Long,
  val teddyVariant: Int = 0,
)

class UnlockComboPicker(
  private val prefs: SharedPreferences? = null,
  private val random: Random = Random.Default,
  private val nowProvider: () -> Long = { System.currentTimeMillis() },
) {
  constructor(
    context: Context,
    random: Random = Random.Default,
    nowProvider: () -> Long = { System.currentTimeMillis() },
  ) : this(
    prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE),
    random = random,
    nowProvider = nowProvider,
  )

  private val choreographyDeck = ArrayDeque<Int>()
  private var lastChoreography: Int = -1
  private var lastSeed: Long = 0L
  private val teddyItems = List(TEDDY_VARIANT_COUNT) { it.toString() }

  private val regularDeck =
    PersistentShuffledDeck(
      prefs = prefs,
      random = random,
      deckKey = KEY_MESSAGE_DECK,
      lastIndexKey = KEY_LAST_MESSAGE_INDEX,
      countKey = KEY_MESSAGE_COUNT,
    )

  private val goodMorningDeck =
    PersistentShuffledDeck(
      prefs = prefs,
      random = random,
      deckKey = KEY_GM_DECK,
      lastIndexKey = KEY_GM_LAST_INDEX,
      countKey = KEY_GM_COUNT,
    )

  private val teddyDeck =
    PersistentShuffledDeck(
      prefs = prefs,
      random = random,
      deckKey = KEY_TEDDY_DECK,
      lastIndexKey = KEY_LAST_TEDDY_VARIANT,
      countKey = KEY_TEDDY_COUNT,
    )

  private var lastGoodMorningIstDate: String? = null
  private var lastMessageShownAtMs: Long? = null

  fun nextAnimationSpec(): UnlockAnimationSpec {
    if (choreographyDeck.isEmpty()) {
      val shuffled = (0 until CHOREOGRAPHY_COUNT).shuffled(random).toMutableList()
      if (shuffled.size > 1 && shuffled.first() == lastChoreography) {
        val swapIdx = random.nextInt(1, shuffled.size)
        val temp = shuffled[0]
        shuffled[0] = shuffled[swapIdx]
        shuffled[swapIdx] = temp
      }
      choreographyDeck.addAll(shuffled)
    }
    val choreography = choreographyDeck.removeFirst()
    lastChoreography = choreography

    var seed = random.nextLong()
    while (seed == lastSeed || seed == 0L) {
      seed = random.nextLong()
    }
    lastSeed = seed

    val teddyVariant = teddyDeck.nextFrom(teddyItems).toIntOrNull() ?: 0

    return UnlockAnimationSpec(
      choreographyIndex = choreography,
      seed = seed,
      teddyVariant = teddyVariant,
    )
  }

  /**
   * Returns a shuffled unlock message only if at least [cooldownMs] (default 30 minutes) has
   * elapsed since the previous unlock message was shown. Returns null during cooldown without
   * advancing or wasting any message in the shuffled decks.
   */
  fun nextMessageIfReady(
    messages: List<String> = UnlockFlashMessages.messages,
    goodMorningMessages: List<String> = UnlockFlashMessages.goodMorningMessages,
    cooldownMs: Long = MESSAGE_COOLDOWN_MS,
  ): String? {
    val nowMs = nowProvider()
    val storedLastShown =
      lastMessageShownAtMs ?: prefs?.getLong(KEY_LAST_MESSAGE_SHOWN_AT_MS, 0L) ?: 0L
    lastMessageShownAtMs = storedLastShown
    if (storedLastShown > 0L && nowMs >= storedLastShown && (nowMs - storedLastShown) < cooldownMs) {
      return null
    }

    val picked = nextMessage(messages = messages, goodMorningMessages = goodMorningMessages)
    if (picked.isNotEmpty()) {
      lastMessageShownAtMs = nowMs
      prefs?.edit()?.putLong(KEY_LAST_MESSAGE_SHOWN_AT_MS, nowMs)?.apply()
    }
    return picked.ifEmpty { null }
  }

  /**
   * Between 05:00 and 11:00 IST, the first unlock of each IST calendar day picks one shuffled
   * Good Morning message (when [goodMorningMessages] is populated) without repeating any line
   * until all Good Morning lines have been shown. All other unlocks use the regular shuffled deck.
   */
  fun nextMessage(
    messages: List<String> = UnlockFlashMessages.messages,
    goodMorningMessages: List<String> = UnlockFlashMessages.goodMorningMessages,
  ): String {
    if (goodMorningMessages.isNotEmpty()) {
      val nowMs = nowProvider()
      val cal = Calendar.getInstance(IST_TIME_ZONE).apply { timeInMillis = nowMs }
      val minuteOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
      if (minuteOfDay in MORNING_START_MINUTE..MORNING_END_MINUTE) {
        val istDateKey =
          "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}-${cal.get(Calendar.DAY_OF_MONTH)}"
        val lastShownDate =
          lastGoodMorningIstDate ?: prefs?.getString(KEY_LAST_GM_IST_DATE, null)
        if (lastShownDate != istDateKey) {
          lastGoodMorningIstDate = istDateKey
          prefs?.edit()?.putString(KEY_LAST_GM_IST_DATE, istDateKey)?.apply()
          return goodMorningDeck.nextFrom(goodMorningMessages)
        }
      }
    }
    return regularDeck.nextFrom(messages)
  }

  private class PersistentShuffledDeck(
    private val prefs: SharedPreferences?,
    private val random: Random,
    private val deckKey: String,
    private val lastIndexKey: String,
    private val countKey: String,
  ) {
    private val deck = ArrayDeque<Int>()
    private var lastIndex: Int = -1
    private var loadedFromPrefs = false

    fun nextFrom(items: List<String>): String {
      if (items.isEmpty()) return ""
      if (items.size == 1) return items.first()

      if (!loadedFromPrefs && prefs != null) {
        loadedFromPrefs = true
        val storedCount = prefs.getInt(countKey, -1)
        lastIndex = prefs.getInt(lastIndexKey, -1)
        if (storedCount == items.size) {
          val raw = prefs.getString(deckKey, "").orEmpty()
          if (raw.isNotEmpty()) {
            val parsed = raw.split(',').mapNotNull { it.toIntOrNull() }.filter { it in items.indices }
            if (parsed.isNotEmpty()) {
              deck.addAll(parsed.distinct())
            }
          }
        }
      }

      if (deck.isEmpty()) {
        val shuffled = items.indices.shuffled(random).toMutableList()
        if (shuffled.size > 1 && shuffled.first() == lastIndex) {
          val swapIdx = random.nextInt(1, shuffled.size)
          val temp = shuffled[0]
          shuffled[0] = shuffled[swapIdx]
          shuffled[swapIdx] = temp
        }
        deck.addAll(shuffled)
      }

      val idx = deck.removeFirst()
      lastIndex = idx

      prefs
        ?.edit()
        ?.putInt(countKey, items.size)
        ?.putInt(lastIndexKey, lastIndex)
        ?.putString(deckKey, deck.joinToString(","))
        ?.apply()

      return items[idx]
    }
  }

  companion object {
    const val CHOREOGRAPHY_COUNT = 12
    const val TEDDY_VARIANT_COUNT = 10
    const val MESSAGE_COOLDOWN_MS = 30L * 60L * 1000L
    private const val PREFS_NAME = "veil_unlock_message_deck"
    private const val KEY_MESSAGE_DECK = "remaining_message_indices"
    private const val KEY_LAST_MESSAGE_INDEX = "last_message_index"
    private const val KEY_MESSAGE_COUNT = "message_count"
    private const val KEY_GM_DECK = "remaining_gm_indices"
    private const val KEY_GM_LAST_INDEX = "last_gm_index"
    private const val KEY_GM_COUNT = "gm_count"
    private const val KEY_TEDDY_DECK = "remaining_teddy_variants"
    private const val KEY_LAST_TEDDY_VARIANT = "last_teddy_variant"
    private const val KEY_TEDDY_COUNT = "teddy_variant_count"
    private const val KEY_LAST_GM_IST_DATE = "last_gm_ist_date"
    private const val KEY_LAST_MESSAGE_SHOWN_AT_MS = "last_message_shown_at_ms"
    private const val MORNING_START_MINUTE = 5 * 60
    private const val MORNING_END_MINUTE = 11 * 60
    private val IST_TIME_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
  }
}
