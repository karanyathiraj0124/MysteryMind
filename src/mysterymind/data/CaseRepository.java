package mysterymind.data;

import java.util.ArrayList;
import mysterymind.model.Case;
import mysterymind.model.Contradiction;
import mysterymind.model.CrimeSceneObject;
import mysterymind.model.CrimeSceneObject.ObjectType;
import mysterymind.model.Deduction;
import mysterymind.model.Evidence;
import mysterymind.model.InterrogationQuestion;
import mysterymind.model.Suspect;

/**
 * Provides all mystery cases using Java objects and ArrayLists (no database).
 * Includes forensic evidence, interactive crime scene objects, interrogation
 * questions/contradictions, and evidence-board deductions.
 */
public class CaseRepository {

    public static ArrayList<Case> loadAllCases() {
        ArrayList<Case> cases = new ArrayList<>();
        cases.add(createRosewoodManorCase());
        cases.add(createHorizonTechCase());
        cases.add(createPoisonedSymphonyCase());
        cases.add(createAlpineExpressCase());
        return cases;
    }

    private static Case createRosewoodManorCase() {
        Case c = new Case(
                "CASE-01",
                "The Vanishing Diamond of Rosewood Manor",
                "A priceless blue diamond vanished from Lord Ashworth's locked study during a stormy charity gala. "
                        + "Three individuals were seen near the study wing between 9:00 PM and 9:30 PM.",
                "Easy",
                "Chef Henri Moreau used pastry flour-coated hands to enter the founding year code (1947) on the safe, "
                        + "left a saffron-stained cotton fiber from his apron inside the latch, and used a tea tray as cover "
                        + "to enter the study unnoticed.",
                "MANOR_STUDY"
        );

        c.addEvidence(new Evidence(
                "E1",
                "Safe Keypad Smudge",
                "Study Wall Safe",
                "Fine white powder coats four digits on the electronic safe keypad.",
                "Forensic lab check confirms the powder is fine pastry flour on keys 1, 9, 4, and 7—the manor's "
                        + "founding year, displayed on a plaque in the kitchen. There are no pry marks on the safe."
        ));
        c.addEvidence(new Evidence(
                "E2",
                "Half-Empty Tea Cup",
                "Side Table near Study Desk",
                "A porcelain cup containing warm chamomile tea sweetened with honey sits untouched.",
                "Lord Ashworth famously despised honey and only drank black Earl Grey. Someone brought this tray "
                        + "into the study shortly before 9:15 PM."
        ));
        c.addEvidence(new Evidence(
                "E3",
                "Muddy Boot Print",
                "Balcony French Doors",
                "A single size-10 boot print in red garden clay rests beside the balcony doors.",
                "Closer inspection reveals the balcony doors were bolted tightly from the inside, meaning no one "
                        + "escaped through the balcony. The print may be from earlier maintenance or a staged distraction."
        ));
        c.addEvidence(new Evidence(
                "E4",
                "Stained Cotton Thread",
                "Inner Hinge of the Safe",
                "A coarse bleached-cotton thread with a bright yellow stain is snagged inside the safe door.",
                "Chemical analysis identifies the yellow dye as culinary saffron—an expensive spice used only in "
                        + "the manor's kitchen."
        ));

        // Interactive Crime Scene Objects (6 objects, 3 with hidden clues)
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS1", "Blood-Stained Letter", ObjectType.LETTER, "Mahogany Study Desk",
                "A sealed envelope spotted with crimson droplets rests beside the blotter. Testing shows the stain is "
                        + "spilled vintage port wine—not blood—covering a heated kitchen audit.",
                285, 455, 86, 62,
                new Evidence("H1", "Kitchen Wine Audit Letter", "Crime Scene - Study Desk",
                        "A reprimand memo found inside the stained envelope.",
                        "Lord Ashworth threatened to dismiss Chef Henri Moreau over six missing bottles of 1947 Bordeaux wine.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS2", "Broken Glass", ObjectType.GLASS, "Beside Side Table",
                "Shattered crystal shards from a knocked-over decanter sparkle on the oak floor. Looks like someone "
                        + "brushed past in a hurry during the 9:15 PM blackout.",
                655, 585, 96, 68, null
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS3", "Suspicious Photograph", ObjectType.PHOTO, "Under Edge of Persian Rug",
                "A candid gala photographer's snapshot slipped beneath the rug edge near the study doorway.",
                455, 675, 95, 65,
                new Evidence("H2", "9:11 PM Corridor Snapshot", "Crime Scene - Persian Rug",
                        "Timestamped photograph of the upstairs study corridor.",
                        "Shows Lady Evelyn on her phone in the hallway while Chef Henri pushes a covered tea trolley toward the study at 9:11 PM.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS4", "Footprints", ObjectType.FOOTPRINTS, "Near Balcony Doors",
                "Red garden clay tracks stop cleanly before the French doors, which remain securely bolted from the inside.",
                110, 660, 125, 76, null
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS5", "Hidden Key", ObjectType.KEY, "Behind Desk Drawer Molding",
                "A tarnished brass utility key taped beneath the side desk molding with a kitchen inventory tag.",
                785, 470, 74, 58,
                new Evidence("H3", "1947 Kitchen Plaque Tag", "Crime Scene - Desk Molding",
                        "Brass key tag inscribed 'Rosewood Est. 1947 - Pantry & Cellar'.",
                        "Confirms kitchen staff saw the manor's 1947 founding code number daily on the kitchen plaque.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS6", "Wristwatch", ObjectType.WATCH, "Study Armchair Cushion",
                "Lord Ashworth's spare gold wristwatch lies between the cushions—its hands stopped at 9:14 PM when it fell.",
                525, 475, 68, 56, null
        ));

        // Suspects with Interrogation Questions & Contradictions
        Suspect s1 = new Suspect(
                "S1",
                "Lady Evelyn Vance",
                "Aristocrat & Distant Cousin",
                "Deeply in debt from underground card games, she argued fiercely with Lord Ashworth about an unpaid "
                        + "loan earlier that evening and lingered near the study hallway at 9:10 PM.",
                "\"I stepped into the upstairs corridor for a private phone call! I wear size-6 heels and wouldn't "
                        + "even know how to open a wall safe.\"",
                false, 35
        );
        s1.addQuestion(new InterrogationQuestion("Q1", "Where exactly were you between 9:10 and 9:20 PM?",
                "\"I stayed by the stairwell landing on an urgent call with my broker. I never set foot inside the study.\"",
                false));
        s1.addQuestion(new InterrogationQuestion("Q2", "Why did guests hear you arguing with Lord Ashworth?",
                "\"Merely a small disagreement about charity seating—nothing to do with money or debts, I assure you!\"",
                true));
        s1.addQuestion(new InterrogationQuestion("Q3", "A gala photo shows a tea trolley passing you at 9:11 PM. Who pushed it?",
                "\"Now that you mention it, Chef Henri wheeled a silver cart right past me toward the study door looking unusually tense.\"",
                false, "H2", "Discover the 9:11 PM Corridor Snapshot in the Crime Scene"));
        s1.addContradiction(new Contradiction("C1",
                "Evelyn claimed she had no money dispute with Lord Ashworth.",
                "H1",
                "While Evelyn lied about avoiding the study wing out of pride, the Wine Audit shows Ashworth's real clash was with Chef Henri—not her.",
                10));

        Suspect s2 = new Suspect(
                "S2",
                "Arthur Pendelton",
                "Head Butler",
                "A 30-year veteran of the estate who wears size-10 leather boots, knows the safe's combination, and "
                        + "was spotted wiping mud from his shoes at 9:25 PM.",
                "\"I checked the outer terrace shutters before the storm broke. That clay near the balcony must have "
                        + "tracked in when I locked the doors from inside earlier.\"",
                false, 40
        );
        s2.addQuestion(new InterrogationQuestion("Q1", "Why were you wiping red clay off size-10 boots at 9:25 PM?",
                "\"I walked the garden terrace at 8:40 PM to latch the outer shutters, then bolted the study balcony from inside.\"",
                false));
        s2.addQuestion(new InterrogationQuestion("Q2", "Who else knows the wall safe code besides you and Lord Ashworth?",
                "\"Nobody officially—though Lord Ashworth foolishly used the estate's founding year, 1947, which hangs on a brass plaque in the kitchen.\"",
                false));
        s2.addQuestion(new InterrogationQuestion("Q3", "Wait—nobody entered the study after 9:00 PM, correct?",
                "\"To my knowledge, the room was empty from 8:50 PM until the theft was discovered!\"",
                true));
        s2.addQuestion(new InterrogationQuestion("Q4", "Forensics confirmed the balcony was bolted from inside. Did you inspect the lock after 9?",
                "\"Yes! I checked it at 8:45 PM. Nobody came through those glass doors—the thief walked in through the main hallway.\"",
                false, "E3", "Investigate Muddy Boot Print in Evidence Locker"));
        s2.addContradiction(new Contradiction("C1",
                "Arthur insisted the study remained empty after 8:50 PM.",
                "E2",
                "The Half-Empty Tea Cup was still warm with honeyed chamomile tea—proving someone delivered a fresh tray right before 9:15 PM!",
                15));

        Suspect s3 = new Suspect(
                "S3",
                "Chef Henri Moreau",
                "Executive Manor Chef",
                "Reprimanded by Lord Ashworth that afternoon over missing cellar vintage wines, he was seen carrying "
                        + "a chamomile tea tray toward the study wing around 9:12 PM.",
                "\"I was preparing tomorrow's brioche dough and sent up soothing tea for the guests. Why would a chef "
                        + "risk his career over a diamond when I barely left the kitchen?\"",
                true, 30
        );
        s3.addQuestion(new InterrogationQuestion("Q1", "Did you leave the kitchen during the 9:00–9:30 PM service?",
                "\"Non! I barely stepped out of the kitchen—I had brioche dough on my hands and sent a runner upstairs!\"",
                true));
        s3.addQuestion(new InterrogationQuestion("Q2", "Who prepared the chamomile tea with honey found in the study?",
                "\"Chamomile with honey is my personal late-night brew. Perhaps a maid picked up the wrong cup by mistake.\"",
                true));
        s3.addQuestion(new InterrogationQuestion("Q3", "Were you disciplined by Lord Ashworth earlier today?",
                "\"A minor inventory misunderstanding. Nothing worth stealing a diamond over!\"",
                false));
        s3.addQuestion(new InterrogationQuestion("Q4", "We recovered Lord Ashworth's wine audit threatening your dismissal. Care to explain?",
                "\"He—he gave me until midnight to repay six vintage bottles! I panicked, alright? Still, you can't prove I opened his safe!\"",
                false, "H1", "Find the Kitchen Wine Audit Letter in the Crime Scene"));
        s3.addContradiction(new Contradiction("C1",
                "Henri swore he barely left the kitchen and sent a runner upstairs.",
                "H2",
                "CONTRADICTION: The 9:11 PM Corridor Snapshot catches Chef Henri personally pushing the tea trolley directly toward the study!",
                25));
        s3.addContradiction(new Contradiction("C2",
                "Henri denied touching the study safe or entering the room.",
                "E1",
                "CONTRADICTION: Fine pastry flour—matching Henri's brioche dough—coated keypad digits 1, 9, 4, and 7 on the wall safe!",
                25));
        s3.addContradiction(new Contradiction("C3",
                "Henri claimed no physical link ties his apron to the safe.",
                "E4",
                "CONTRADICTION: A coarse bleached-cotton thread dyed with culinary saffron was snagged inside the safe door hinge!",
                20));

        c.addSuspect(s1);
        c.addSuspect(s2);
        c.addSuspect(s3);

        // Evidence Connection Board Deductions
        c.addDeduction(new Deduction(
                "D1",
                "The 1947 Flour Code",
                "Pastry flour on keypad digits 1, 9, 4, and 7 matches the manor's 1947 founding year posted in the kitchen.",
                "E1", "H3",
                "INTEL UNLOCKED: The thief did not crack the safe—they knew the 1947 kitchen plaque by heart and typed it with flour-dusted fingers."
        ));
        c.addDeduction(new Deduction(
                "D2",
                "A Culinary Cover",
                "The warm honeyed chamomile tea was carried in by someone wearing a saffron-stained kitchen apron.",
                "E2", "E4",
                "INTEL UNLOCKED: Using a tea tray allowed the culprit to walk past gala guests openly before snagging their apron on the safe hinge."
        ));
        c.addDeduction(new Deduction(
                "D3",
                "Motive & Opportunity Confirmed",
                "Facing dismissal over missing Bordeaux wines, Chef Henri was photographed pushing the tea cart at 9:11 PM.",
                "H1", "H2",
                "SECRET REVEALED: Chef Henri planned to pawn the diamond before midnight to cover his cellar debt and escape dismissal!"
        ));

        return c;
    }

    private static Case createHorizonTechCase() {
        Case c = new Case(
                "CASE-02",
                "Midnight Signal at Horizon Tech",
                "Next-generation AI chip blueprints were stolen from Lab 4B at 11:45 PM. The lab requires keycard entry, "
                        + "and server logs show a high-speed local USB transfer during a brief camera blackout.",
                "Medium",
                "IT Administrator Devon Kapoor ('D.K.') scheduled the 11:40 PM security camera reboot as cover, slipped into "
                        + "Lab 4B right after Marcus exited without swiping, and copied the encrypted archive at Terminal 3.",
                "TECH_LAB"
        );

        c.addEvidence(new Evidence(
                "E1",
                "Keycard Door Log",
                "Lab 4B Entrance",
                "Electronic badge records show two entries between 11:25 PM and midnight.",
                "Marcus Vance badged in at 11:30 PM, and Elena Rostova badged in at 11:52 PM. However, the exit sensor "
                        + "was propped open for 40 seconds at 11:32 PM—allowing someone to slip in without swiping."
        ));
        c.addEvidence(new Evidence(
                "E2",
                "Espresso Mug",
                "Beside Terminal 3",
                "A ceramic company mug sits near Terminal 3 with faint crimson lip balm on the rim.",
                "The coffee inside is completely cold, suggesting it had been sitting there since late afternoon rather "
                        + "than midnight."
        ));
        c.addEvidence(new Evidence(
                "E3",
                "USB Transfer Audit",
                "Main Lab Server",
                "A 12 GB encrypted archive was copied onto an unregistered flash drive.",
                "The transfer started at 11:42 PM and ended at 11:46 PM—matching the exact 6-minute window when all "
                        + "fourth-floor security cameras rebooted for a maintenance patch."
        ));
        c.addEvidence(new Evidence(
                "E4",
                "Shredded Sticky Note",
                "Trash Bin under Terminal 3",
                "Torn yellow paper fragments recovered from the bin beneath the server terminal.",
                "Reassembled text reads: 'Camera reboot window 11:40–11:46. Admin override PIN: 8841. - D.K.'"
        ));

        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS1", "Blood-Stained Letter", ObjectType.LETTER, "Terminal 3 Workstation",
                "A formal HR envelope stained with red ink lies beside the keyboard—revealing a pending IT audit warning.",
                270, 460, 88, 62,
                new Evidence("H1", "Red-Marked IT Audit Warning", "Crime Scene - Terminal 3 Desk",
                        "Confidential HR notice marked in red ink.",
                        "Devon Kapoor was placed under review for unauthorized remote admin scripts two days before the breach.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS2", "Broken Glass", ObjectType.GLASS, "Server Rack Corridor",
                "A cracked tempered-glass badge holder lies near the doorway where someone rushed out in the dark.",
                670, 585, 95, 65, null
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS3", "Suspicious Photograph", ObjectType.PHOTO, "Security Printout Tray",
                "A still security frame from the parking exit gate printed before the fourth-floor cameras went offline.",
                455, 665, 95, 65,
                new Evidence("H2", "11:36 PM Garage Exit Frame", "Crime Scene - Printout Tray",
                        "Parking gate camera still frame.",
                        "Confirms Marcus Vance's sedan exited the company garage at 11:36 PM—six minutes before the 11:42 PM USB copy.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS4", "Footprints", ObjectType.FOOTPRINTS, "Raised Floor Tiles",
                "Faint rubber-sole scuffs trail from the propped Lab 4B entrance straight toward Terminal 3.",
                115, 655, 125, 76, null
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS5", "Hidden Key", ObjectType.KEY, "Behind Monitor Stand",
                "A hardware security key/dongle tucked behind the dual-monitor arm at Terminal 3.",
                780, 465, 76, 58,
                new Evidence("H3", "Admin Override Dongle (D.K.)", "Crime Scene - Monitor Stand",
                        "Physical USB-C maintenance dongle engraved 'D.K. - Local Maint'.",
                        "Terminal 3 requires BOTH this physical admin dongle and PIN 8841 to mount unencrypted external drives.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS6", "Wristwatch", ObjectType.WATCH, "Lab Bench Corner",
                "A smart fitness band left charging on the side bench, synced to an afternoon lab calibration session.",
                525, 470, 68, 56, null
        ));

        Suspect s1 = new Suspect("S1", "Marcus Vance", "Senior Hardware Architect",
                "Recently passed over for Lead Architect; his keycard unlocked Lab 4B at 11:30 PM just twelve minutes "
                        + "before the breach.",
                "\"I forgot my blazer inside the lab, grabbed it quickly, and held the door while checking my messages. "
                        + "My car left the parking garage at 11:36 PM—check the gate logs!\"",
                false, 35);
        s1.addQuestion(new InterrogationQuestion("Q1", "Why did you prop the Lab 4B door open for 40 seconds at 11:32 PM?",
                "\"I was replying to a text with my shoulder against the door! I didn't notice anyone in the hallway behind me.\"",
                false));
        s1.addQuestion(new InterrogationQuestion("Q2", "Were you upset about losing the Lead Architect promotion?",
                "\"Furious, honestly—but I wouldn't torpedo my own chip architecture by leaking it to competitors.\"",
                false));
        s1.addQuestion(new InterrogationQuestion("Q3", "The garage camera shows you leaving at 11:36 PM. Did you see anyone on floor 4?",
                "\"Now that I think back, I heard the stairwell fire door click shut right after I walked out of Lab 4B.\"",
                false, "H2", "Find the 11:36 PM Garage Exit Frame in the Crime Scene"));

        Suspect s2 = new Suspect("S2", "Elena Rostova", "Lead Security Analyst",
                "Wears crimson lip balm matching the mug at Terminal 3, had decryption utilities installed, and entered "
                        + "Lab 4B at 11:52 PM.",
                "\"I drank espresso there at 4 PM! At 11:50 PM my pager fired an unauthorized-USB alert, so I sprinted "
                        + "into Lab 4B to lock down the server.\"",
                false, 40);
        s2.addQuestion(new InterrogationQuestion("Q1", "Why was your mug found right beside Terminal 3?",
                "\"I worked at Terminal 3 during the afternoon patch review. Touch the mug—it's stone cold!\"",
                false));
        s2.addQuestion(new InterrogationQuestion("Q2", "Why didn't the cameras catch the thief at 11:42 PM?",
                "\"Someone pushed a local camera reboot from 11:40 to 11:46. Only IT Systems Admin has override authority for that.\"",
                false));
        s2.addQuestion(new InterrogationQuestion("Q3", "Your badge log shows entry at 11:52 PM. Was anything unusual at the door?",
                "\"Yes! A tiny piece of electrical tape was wedged near the exit sensor, as if someone waited for the latch to stay open earlier.\"",
                false, "E1", "Investigate Keycard Door Log in Evidence Locker"));

        Suspect s3 = new Suspect("S3", "Devon Kapoor", "IT Systems Administrator",
                "Shares the initials 'D.K.', controls the building camera maintenance schedule, and was conspicuously "
                        + "absent from the keycard entry log.",
                "\"I triggered the routine security camera patch remotely from home! My badge never touched Lab 4B's "
                        + "reader, so I couldn't possibly have plugged in a USB drive.\"",
                true, 30);
        s3.addQuestion(new InterrogationQuestion("Q1", "Where were you between 11:30 PM and midnight?",
                "\"At my apartment across town! I kicked off the camera maintenance script remotely via VPN.\"",
                true));
        s3.addQuestion(new InterrogationQuestion("Q2", "Can Terminal 3 copy 12 GB to USB remotely without someone sitting at the desk?",
                "\"Impossible—wait, I mean, only someone physically inside Lab 4B with local admin PIN could do that.\"",
                true));
        s3.addQuestion(new InterrogationQuestion("Q3", "How was your work standing with HR this week?",
                "\"Everything's fine! Routine IT compliance review, nothing serious.\"",
                true));
        s3.addQuestion(new InterrogationQuestion("Q4", "We found your physical 'D.K.' override dongle behind Terminal 3. Why was it there?",
                "\"I—I must have left it plugged in earlier this week! Wait... you can't prove I wrote that PIN down!\"",
                false, "H3", "Discover Admin Override Dongle in the Crime Scene"));
        s3.addContradiction(new Contradiction("C1",
                "Devon claimed he stayed home and couldn't have touched Terminal 3.",
                "E4",
                "CONTRADICTION: Shredded sticky note fragments under Terminal 3 carry Devon's initials 'D.K.', PIN 8841, and the exact 11:40–11:46 blackout window!",
                25));
        s3.addContradiction(new Contradiction("C2",
                "Devon insisted nobody could enter Lab 4B without swiping a badge.",
                "E1",
                "CONTRADICTION: The exit sensor was propped open for 40 seconds at 11:32 PM—letting Devon slip inside unlogged!",
                20));
        s3.addContradiction(new Contradiction("C3",
                "Devon claimed his HR standing was completely clean.",
                "H1",
                "CONTRADICTION: The Red-Marked HR Audit proves Devon faced imminent termination over unauthorized scripts!",
                20));

        Suspect s4 = new Suspect("S4", "Priya Nair", "Product Manager",
                "Had a heated argument with the CTO over delaying the chip launch and remained on the fourth floor "
                        + "until 11:55 PM.",
                "\"I was rehearsing tomorrow's board presentation in Conference Room 4A. I don't even have server admin "
                        + "credentials to unlock Terminal 3.\"",
                false, 25);
        s4.addQuestion(new InterrogationQuestion("Q1", "Why were you still on the fourth floor near midnight?",
                "\"Our launch deck kept changing after the CTO meeting. I stayed in Conference Room 4A rehearsing.\"",
                false));
        s4.addQuestion(new InterrogationQuestion("Q2", "Did you hear anyone in the corridor before 11:40 PM?",
                "\"I saw Devon Kapoor hurrying past the glass partition around 11:31 PM—he claimed he was checking router cables.\"",
                false, "E3", "Investigate USB Transfer Audit in Evidence Locker"));

        c.addSuspect(s1);
        c.addSuspect(s2);
        c.addSuspect(s3);
        c.addSuspect(s4);

        c.addDeduction(new Deduction(
                "D1", "The Piggyback Entry",
                "Marcus left the building at 11:36 PM, proving the real intruder slipped through the propped door at 11:32 PM.",
                "E1", "H2",
                "INTEL UNLOCKED: Marcus Vance's alibi holds—someone waited in the corridor to slip inside without a badge swipe."
        ));
        c.addDeduction(new Deduction(
                "D2", "The Blackout Window",
                "The 11:42–11:46 PM USB transfer matches the exact 11:40–11:46 camera reboot written on D.K.'s sticky note.",
                "E3", "E4",
                "INTEL UNLOCKED: The camera reboot wasn't routine maintenance—it was timed specifically to mask the 4-minute USB theft."
        ));
        c.addDeduction(new Deduction(
                "D3", "Inside Job by D.K.",
                "Facing an HR audit over unauthorized scripts, Devon Kapoor used his physical 'D.K.' dongle at Terminal 3.",
                "H1", "H3",
                "SECRET REVEALED: Knowing he was about to be fired, Devon stole the AI blueprints to sell to a rival firm!"
        ));

        return c;
    }

    private static Case createPoisonedSymphonyCase() {
        Case c = new Case(
                "CASE-03",
                "The Poisoned Symphony",
                "Maestro Julian Sterling collapsed backstage during intermission at the Grand Opera House. "
                        + "Toxicology confirms a fast-acting paralytic mixed into his private mineral water bottle.",
                "Hard",
                "Photographer Victor Thorne used a fine chemical syringe from his darkroom kit to inject the Maestro's "
                        + "water bottle beneath the label at 7:15 PM, leaving silver nitrate residue on the conductor's score "
                        + "and discarding a 22-minute darkroom timer backstage.",
                "OPERA_BACKSTAGE"
        );

        c.addEvidence(new Evidence(
                "E1",
                "Water Bottle Cap",
                "Maestro's Dressing Table",
                "The bottle's plastic security ring appears unbroken at first glance.",
                "Under magnification, a microscopic needle puncture passes diagonally beneath the bottle's paper label "
                        + "near the neck—showing deliberate concealment."
        ));
        c.addEvidence(new Evidence(
                "E2",
                "Smudged Conductor's Score",
                "Backstage Music Stand",
                "Dark grayish-brown smudges appear on page 14 beside the Maestro's water break cue.",
                "Lab testing identifies the smudge as silver nitrate—a light-sensitive chemical commonly handled in "
                        + "traditional film darkrooms."
        ));
        c.addEvidence(new Evidence(
                "E3",
                "Digital Countdown Timer",
                "Backstage Trash Bin",
                "A small black timer set to 22 minutes was found wrapped in paper towels.",
                "It is a dual-channel darkroom processing timer. Twenty-two minutes matches the exact interval between "
                        + "the Maestro's sip and his collapse at intermission."
        ));
        c.addEvidence(new Evidence(
                "E4",
                "VIP Backstage Pass Stub",
                "Stage Door Security Desk",
                "A visitor pass stamped at 7:15 PM issued to 'V. Thorne' has no recorded sign-out time.",
                "Witnesses confirm the Maestro's water bottle was already placed on his dressing table by 7:10 PM."
        ));

        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS1", "Blood-Stained Letter", ObjectType.LETTER, "Dressing Room Vanity",
                "A legal letter smudged with crimson stage greasepaint lies crumpled near the mirror.",
                275, 455, 86, 62,
                new Evidence("H1", "Royalty Lawsuit Notice", "Crime Scene - Vanity Mirror",
                        "Legal notice from Maestro Sterling's attorney.",
                        "Maestro Sterling threatened to sue photographer Victor Thorne for selling private rehearsal archives.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS2", "Broken Glass", ObjectType.GLASS, "Stage Wings Floor",
                "A shattered rosin bottle from a violin case lies beside the curtain rope—spilled during the intermission panic.",
                665, 585, 95, 65, null
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS3", "Suspicious Photograph", ObjectType.PHOTO, "Inside Sheet Music Folder",
                "A freshly developed 35mm contact sheet tucked hastily inside a spare folio.",
                455, 670, 95, 65,
                new Evidence("H2", "7:18 PM Contact Sheet", "Crime Scene - Music Folder",
                        "Timestamped darkroom proof sheet.",
                        "Proves Victor Thorne was upstairs right outside the Maestro's dressing room at 7:18 PM—not in the basement.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS4", "Footprints", ObjectType.FOOTPRINTS, "Backstage Corridor",
                "Chalk-dust shoe prints lead toward the basement darkroom stairwell.",
                110, 660, 125, 76, null
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS5", "Hidden Key", ObjectType.KEY, "Under Velvet Curtain Hem",
                "A small silver locker key clipped inside an empty 35mm film canister.",
                785, 465, 74, 58,
                new Evidence("H3", "Darkroom Chemical Locker Key", "Crime Scene - Curtain Hem",
                        "Key opening Victor Thorne's darkroom supply cabinet.",
                        "Inside the cabinet sit fine-gauge chemical syringes matching the diagonal needle puncture on the water bottle.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS6", "Wristwatch", ObjectType.WATCH, "Conductor's Podium Stool",
                "Maestro Sterling's brass chronograph rests beside his baton, ticking steadily past intermission.",
                525, 470, 68, 56, null
        ));

        Suspect s1 = new Suspect("S1", "Clara Sterling", "Lead Violinist & Estranged Wife",
                "Stands to inherit the Maestro's fortune and argued bitterly with him before Act I when he reassigned "
                        + "her featured violin solo.",
                "\"Our marriage was crumbling, yes, and he humiliated me—but I sat on stage under bright spotlights in "
                        + "front of 800 audience members for the entire act!\"",
                false, 35);
        s1.addQuestion(new InterrogationQuestion("Q1", "Did you go near the dressing room after your argument?",
                "\"No! I went straight to tuning backstage with the concertmaster, then sat on stage under full lights.\"",
                false));
        s1.addQuestion(new InterrogationQuestion("Q2", "Did anyone else have a grudge against Julian tonight?",
                "\"He threatened to ruin Victor Thorne's career over unlicensed concert prints—Victor was pale with rage.\"",
                false, "H1", "Find the Royalty Lawsuit Notice in the Crime Scene"));

        Suspect s2 = new Suspect("S2", "Victor Thorne", "Stage Photographer & Archivist",
                "Works with silver nitrate film solutions, signed in backstage at 7:15 PM, and keeps fine chemical "
                        + "syringes and processing timers in his equipment bag.",
                "\"I've documented the Maestro's concerts for a decade! I took pre-show portraits at 7:15 and stayed "
                        + "downstairs in the basement darkroom developing film.\"",
                true, 30);
        s2.addQuestion(new InterrogationQuestion("Q1", "Where were you between 7:15 and 7:30 PM?",
                "\"Locked in the basement darkroom! I never stepped back up to the dressing-room hallway.\"",
                true));
        s2.addQuestion(new InterrogationQuestion("Q2", "Did you touch the Maestro's music score or dressing table?",
                "\"Never! Photographers aren't allowed near the Maestro's table or podium.\"",
                true));
        s2.addQuestion(new InterrogationQuestion("Q3", "Why do you carry silver nitrate and timers?",
                "\"Standard analog darkroom chemistry—my chemicals never leave the basement.\"",
                true));
        s2.addQuestion(new InterrogationQuestion("Q4", "We unlocked your chemical locker and found fine-gauge syringes. Care to explain?",
                "\"Every darkroom uses fine syringes for developer dosing! That proves nothing without placing me at the bottle!\"",
                false, "H3", "Discover Darkroom Chemical Locker Key in the Crime Scene"));
        s2.addContradiction(new Contradiction("C1",
                "Victor swore he stayed in the basement darkroom after 7:15 PM.",
                "H2",
                "CONTRADICTION: The 7:18 PM Contact Sheet proves Victor was upstairs right outside the Maestro's dressing room!",
                25));
        s2.addContradiction(new Contradiction("C2",
                "Victor denied touching the conductor's score or leaving chemicals backstage.",
                "E2",
                "CONTRADICTION: Silver nitrate from his darkroom stained page 14 right beside the Maestro's water break cue!",
                25));
        s2.addContradiction(new Contradiction("C3",
                "Victor claimed his darkroom timers never left the basement.",
                "E3",
                "CONTRADICTION: His 22-minute darkroom timer was recovered from the backstage trash bin!",
                20));

        Suspect s3 = new Suspect("S3", "Dr. Sebastian Reed", "Resident Orchestra Physician",
                "Carries medical syringes in his kit and learned last week that the Maestro planned to report him to "
                        + "the medical board.",
                "\"I carry emergency epinephrine syringes, not neurotoxins. Ushers can confirm I remained in Box Seat C "
                        + "until the stage manager summoned me.\"",
                false, 40);
        s3.addQuestion(new InterrogationQuestion("Q1", "Aren't your medical syringes capable of puncturing a bottle neck?",
                "\"Look closely at the puncture—no clinician risks snapping a bevel through thick neck plastic unless using a rigid chemical needle.\"",
                false, "E1", "Investigate Water Bottle Cap in Evidence Locker"));

        Suspect s4 = new Suspect("S4", "Nina Alvarez", "Backstage Stage Manager",
                "Holds master backstage keys, delivered the water bottle at 7:10 PM, and was caught on camera pacing "
                        + "outside the dressing room.",
                "\"Delivering water before curtain is my routine duty! Half the crew and several VIP guests walked past "
                        + "that dressing table before the show started.\"",
                false, 30);
        s4.addQuestion(new InterrogationQuestion("Q1", "Why were you pacing outside the dressing room?",
                "\"The Maestro was late for cue call! I was checking my stopwatch, not tampering with his drink.\"",
                false));
        s4.addQuestion(new InterrogationQuestion("Q2", "Security logged V. Thorne arriving at 7:15 PM. Did you see him?",
                "\"Yes! I saw Victor slip past the dressing room door around 7:17 PM carrying a small black case and smelling of fixer fluid.\"",
                false, "E4", "Investigate VIP Backstage Pass Stub in Evidence Locker"));

        c.addSuspect(s1);
        c.addSuspect(s2);
        c.addSuspect(s3);
        c.addSuspect(s4);

        c.addDeduction(new Deduction(
                "D1", "Precision Needle",
                "The concealed diagonal puncture beneath the bottle label matches the fine syringes in Victor's darkroom locker.",
                "E1", "H3",
                "INTEL UNLOCKED: The poisoner knew how to hide a needle entry below the paper label using a darkroom chemical syringe."
        ));
        c.addDeduction(new Deduction(
                "D2", "Darkroom Signature",
                "Silver nitrate smudges by the water cue and a discarded 22-minute darkroom timer link the crime to film processing.",
                "E2", "E3",
                "INTEL UNLOCKED: The culprit timed the Maestro's collapse to intermission so suspicion would fall on stage crew."
        ));
        c.addDeduction(new Deduction(
                "D3", "Broken Alibi & Motive",
                "Facing a ruinous royalty lawsuit, Victor lied about staying in the basement and stood outside the room at 7:18 PM.",
                "H1", "H2",
                "SECRET REVEALED: Victor Thorne poisoned the Maestro to stop the archive lawsuit before opening night ended!"
        ));

        return c;
    }

    private static Case createAlpineExpressCase() {
        Case c = new Case(
                "CASE-04",
                "Shadows on the Alpine Express",
                "Sealed diplomatic letters vanished from Compartment 4 aboard the overnight train while it passed "
                        + "through a pitch-black six-minute mountain tunnel at 1:18 AM.",
                "Medium",
                "Night Steward Henri Laurent used his active master key inside the dark tunnel, snagged his navy wool "
                        + "uniform coat on the overhead rack, cracked his chiming pocket watch crystal, and forged a 1:16 AM "
                        + "dining slip to fake an alibi.",
                "TRAIN_CABIN"
        );

        c.addEvidence(new Evidence(
                "E1",
                "Undamaged Brass Deadbolt",
                "Compartment 4 Door",
                "The cabin door was locked again after the theft with zero scratches on the keyhole.",
                "Only an active railway master key—or the courier's spare key—could silently lock and unlock the "
                        + "compartment in total darkness."
        ));
        c.addEvidence(new Evidence(
                "E2",
                "Navy Wool Coat Fiber",
                "Overhead Luggage Buckle",
                "A coarse dark navy wool thread is snagged on the brass buckle right above the briefcase.",
                "The fiber matches heavy-gauge winter uniform fabric issued to railway staff rather than fine tailored "
                        + "evening coats."
        ));
        c.addEvidence(new Evidence(
                "E3",
                "Shattered Watch Crystal",
                "Under Lower Berth",
                "Tiny curved glass shards glitter beneath the bed; the courier also heard a faint 1:18 AM chime.",
                "The shards come from a standard convex pocket watch crystal struck against the metal bed frame in the "
                        + "dark."
        ));
        c.addEvidence(new Evidence(
                "E4",
                "Forged Dining Car Receipt",
                "Corridor Waste Bin",
                "A crumpled receipt dated 1:16 AM for two cognacs bears the conductor's initials.",
                "The conductor confirmed he was asleep in Car 1 at 1:16 AM—meaning someone wrote the slip themselves to "
                        + "establish a false alibi."
        ));

        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS1", "Blood-Stained Letter", ObjectType.LETTER, "Beside Diplomatic Briefcase",
                "The outer diplomatic pouch flap is torn with crimson sealing-wax smears—concealing a crumpled slip behind the radiator.",
                280, 455, 86, 62,
                new Evidence("H1", "Steward's Gambling Debt Notice", "Crime Scene - Behind Radiator",
                        "Final collection notice dropped during the dark tunnel struggle.",
                        "Addressed to Night Steward Henri Laurent—demanding 15,000 francs by dawn in Geneva.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS2", "Broken Glass", ObjectType.GLASS, "Under Lower Berth",
                "Curved mineral crystal splinters glisten on the wool carpet beneath the sleeper bunk.",
                660, 585, 95, 65, null
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS3", "Suspicious Photograph", ObjectType.PHOTO, "Steward's Inspection Clipboard",
                "An official railway crew inspection photo clipped inside the compartment service binder.",
                455, 670, 95, 65,
                new Evidence("H2", "Uniform Coat Inspection Tag", "Crime Scene - Service Binder",
                        "Crew uniform log & close-up inspection photo.",
                        "Shows Henri Laurent's navy wool coat cuff with a fresh brass-buckle tear and his pocket watch missing its crystal.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS4", "Footprints", ObjectType.FOOTPRINTS, "Cabin Threshold Carpet",
                "Damp Alpine snow-melt footprints stop right inside the compartment doorway.",
                110, 660, 125, 76, null
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS5", "Hidden Key", ObjectType.KEY, "Under Corridor Carpet Edge",
                "A small brass pantry key wedged under the corridor runner alongside a torn receipt pad.",
                785, 465, 74, 58,
                new Evidence("H3", "Missing-Carbon Receipt Pad", "Crime Scene - Corridor Carpet",
                        "Dining Car receipt book hidden beneath the runner.",
                        "Page #42—the 1:16 AM cognac receipt—was torn out manually without any server counter log.",
                        true)
        ));
        c.addCrimeSceneObject(new CrimeSceneObject(
                "CS6", "Wristwatch", ObjectType.WATCH, "Nightstand Beside Lamp",
                "The diplomatic courier's own gold wristwatch rests untouched on the nightstand with an unbroken face.",
                525, 470, 68, 56, null
        ));

        Suspect s1 = new Suspect("S1", "Inspector Thomas Briggs", "Retired Railway Official",
                "Keeps an old brass railway master key as a keepsake and wears a dark navy tweed jacket.",
                "\"My souvenir key hasn't opened modern locks in ten years, and my tweed jacket has every thread intact. "
                        + "I was fast asleep in Compartment 6.\"",
                false, 35);
        s1.addQuestion(new InterrogationQuestion("Q1", "Could your souvenir master key open Compartment 4?",
                "\"Look at the teeth—the Alpine Express upgraded its deadbolts in 2018. Only active crew keys work now.\"",
                false, "E1", "Investigate Undamaged Brass Deadbolt in Evidence Locker"));

        Suspect s2 = new Suspect("S2", "Countess Sofia Volkov", "Diplomatic Attaché",
                "Knew the value of the sealed letters, dined beside the courier earlier, and wears an antique chiming "
                        + "pendant watch.",
                "\"Look at my pendant watch—its crystal is completely unbroken! I was admiring the snow peaks from the "
                        + "rear observation lounge.\"",
                false, 35);
        s2.addQuestion(new InterrogationQuestion("Q1", "The courier heard a faint chime at 1:18 AM. Isn't that your pendant watch?",
                "\"Inspect the glass yourself—not a scratch! Besides, railway stewards also carry chiming pocket watches.\"",
                false, "E3", "Investigate Shattered Watch Crystal in Evidence Locker"));

        Suspect s3 = new Suspect("S3", "Henri Laurent", "Night Train Steward",
                "Carries an active master key, wears a coarse navy-blue wool uniform coat, and owns a pocket watch "
                        + "whose crystal is noticeably missing.",
                "\"My watch glass broke three days ago when I dropped it! Besides, I couldn't have been in Compartment 4—"
                        + "I was serving cognac in the Dining Car at 1:16 AM!\"",
                true, 30);
        s3.addQuestion(new InterrogationQuestion("Q1", "Where were you during the six-minute mountain tunnel at 1:18 AM?",
                "\"Pouring two cognacs in the Dining Car! I even have the signed 1:16 AM receipt!\"",
                true));
        s3.addQuestion(new InterrogationQuestion("Q2", "When did your pocket watch lose its crystal?",
                "\"Three days ago in Zurich—never stepped near Compartment 4 tonight!\"",
                true));
        s3.addQuestion(new InterrogationQuestion("Q3", "Do you have any pressing financial troubles?",
                "\"A steward's life is modest, Detective, nothing out of the ordinary.\"",
                true));
        s3.addQuestion(new InterrogationQuestion("Q4", "We found a 15,000-franc Marseille debt notice addressed to you behind the radiator. Explain!",
                "\"Mon dieu... I dropped it in the dark! Listen, they promised to clear my debt if I handed over those letters in Geneva!\"",
                false, "H1", "Find Steward's Gambling Debt Notice in the Crime Scene"));
        s3.addContradiction(new Contradiction("C1",
                "Henri swore he was serving cognac in the Dining Car at 1:16 AM.",
                "E4",
                "CONTRADICTION: The conductor was asleep in Car 1—proving the 1:16 AM receipt was forged as a fake alibi!",
                25));
        s3.addContradiction(new Contradiction("C2",
                "Henri claimed his pocket watch broke three days ago in Zurich.",
                "E3",
                "CONTRADICTION: Fresh curved crystal shards under the lower berth match the 1:18 AM chime heard during the theft!",
                25));
        s3.addContradiction(new Contradiction("C3",
                "Henri denied snagging his uniform inside Compartment 4.",
                "H2",
                "CONTRADICTION: The Uniform Coat Inspection Tag documents a fresh snag matching the coarse navy wool fiber above the briefcase!",
                20));

        c.addSuspect(s1);
        c.addSuspect(s2);
        c.addSuspect(s3);

        c.addDeduction(new Deduction(
                "D1", "Staff Access in the Dark",
                "An undamaged deadbolt plus coarse railway-issue wool snagged above the briefcase proves active staff entered in the dark.",
                "E1", "E2",
                "INTEL UNLOCKED: Only someone holding a current railway master key and winter uniform coat could have entered Compartment 4."
        ));
        c.addDeduction(new Deduction(
                "D2", "The 1:18 AM Chime",
                "Shattered convex glass under the berth matches Henri Laurent's newly damaged pocket watch and torn coat cuff.",
                "E3", "H2",
                "INTEL UNLOCKED: Laurent struck his watch against the berth while reaching in the dark at 1:18 AM."
        ));
        c.addDeduction(new Deduction(
                "D3", "Fabricated Dining Alibi",
                "With the forged 1:16 AM receipt torn from the hidden receipt pad, Henri Laurent faked his Dining Car presence.",
                "E4", "H3",
                "SECRET REVEALED: Cornered by 15,000 francs in gambling debts, Steward Henri Laurent planned to hand off the letters in Geneva!"
        ));

        return c;
    }
}
