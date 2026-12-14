// The Village Builder. Grew up in a town that emptied when its work dried up; hopeful about it,
// not bitter. Each world rolls one hometown (persona.json "rolls"), which sets their job, their
// first worry and how they talk about home. Act 1 lives here: meeting.ink and quests.ink.
//
// Voice rules: the first line is about something the player did. They apologize for snooping.
// Home gets one light mention, then a deflection. Problems belong to the village, not the player.

VAR hometown = ""
VAR line = ""
VAR gift = ""
VAR villager_name = ""
VAR village_name = ""
VAR player_name = ""
VAR today = 0

// 0: not met. 1: introduced, the player left early. 2: met.
VAR met = 0
VAR stayed = false

VAR done_push = false
VAR done_rest = false
VAR done_beds = false
VAR done_pot = false
VAR done_work = false
VAR done_water = false
VAR done_carry = false
VAR wrote_farmer = false

// First meeting: whether the player helped with the object they carry, and whether they teased
// first. Both come back much later. meeting_asked tells a quest knot the meeting already asked.
VAR helped_first = false
VAR teased_first = false
VAR meeting_asked = false

// Pacing. The first talk each day earns a little trust (capped), and they bring up at most one
// new lesson a day, so visiting them is a habit, not a queue.
VAR last_talk_day = -1
VAR daily_trust = 0
VAR lesson_day = -1
VAR more_tomorrow = false

VAR quest_ready = false
VAR quest_open = false
VAR interrupted = false

// What the player says to open a conversation, shown in the villager's menu. It follows what is
// going on between them, so the entry never reads the same when something has changed.
=== function menu() ===
{
- interrupted:
    ~ return "Where were we?"
- met == 0:
    ~ return "Hello."
- met == 1:
    ~ return "Got a minute now?"
- count("collapsed") > 0 and not carry:
    ~ return "Are you all right?"
- quest_ready:
    ~ return "I did what you asked."
- scene_ready():
    ~ return "Anything on your mind?"
- quest_open:
    ~ return "About what you asked me to do..."
}
{demeanor():
- "stern":
    ~ return "Hello."
- "guarded":
    ~ return "Got a moment?"
}
{hometown:
- "mill": ~ return "How's the starter?"
- "mine": ~ return "Fixed the lamp yet?"
- "harbor": ~ return "How's the net holding?"
- "roads": ~ return "Am I on the map yet?"
- "forest": ~ return "Is it a heron yet?"
}
~ return "Still carrying that bottle?"

// The first thing they say when the player comes back to a conversation they walked away from.
=== function resumed() ===
{demeanor():
- "stern": ~ return "As I was saying."
- "guarded": ~ return "Right. Where was I."
}
~ temp pick = RANDOM(1, 3)
{pick:
- 1: ~ return "Oh, there you are. As I was saying..."
- 2: ~ return "Where was I? Oh, yes."
}
~ return "Right, sorry. As I was saying..."

=== greet ===
# label: Talk
{
- met == 0:
    -> meeting
- met == 1:
    -> meeting.resume
}
-> checkin -> next

=== next ===
~ more_tomorrow = false
{lesson_day == today:
    ~ more_tomorrow = next_step() != ""
    -> idle
}
{next_step():
- "push": -> push_offer
- "rest": -> rest_offer
- "pot": -> pot_offer
- "work": -> work_offer
- "water": -> water_offer
- "farmer": -> farmer_letter
- "beds": -> beds_offer
}
-> idle

// The next Act 1 step, or "": a discovered village's push first, then the first worry from home,
// then the other lessons in order. A quest already started is passed over, so one that waits on
// the world (a newcomer, say) never holds the next lesson back.
=== function next_step() ===
{
- check("discovered") and not push:
    ~ return "push"
- worry() == "rest" and not rest:
    ~ return "rest"
- worry() == "pot" and not pot and check("hunger_on"):
    ~ return "pot"
- worry() == "work" and not work:
    ~ return "work"
- worry() == "water" and not water and check("thirst_on"):
    ~ return "water"
- first_worry_started() and check("has_farm") and not wrote_farmer:
    ~ return "farmer"
- not beds:
    ~ return "beds"
- not pot and check("hunger_on"):
    ~ return "pot"
- not work:
    ~ return "work"
- not water and check("thirst_on"):
    ~ return "water"
}
~ return ""

// Asked by the game before an open quest's waiting lines: a new lesson goes ahead of them.
=== function scene_ready() ===
~ return met == 2 and lesson_day != today and next_step() != ""

=== function daily() ===
{today != last_talk_day:
    ~ last_talk_day = today
    {daily_trust < 8:
        ~ daily_trust = daily_trust + 1
        ~ trust(1)
    }
}

=== function first_worry_started() ===
{worry():
- "rest": ~ return rest > 0
- "pot": ~ return pot > 0 or not check("hunger_on")
- "work": ~ return work > 0
- "water": ~ return water > 0 or not check("thirst_on")
}
~ return beds > 0

=== function done_all() ===
~ return (done_push or not check("discovered")) and done_beds and (done_pot or not check("hunger_on")) and done_work and (done_water or not check("thirst_on"))

// The first thing they look for, from what killed their town.
=== function worry() ===
{ hometown:
- "mine": ~ return "rest"
- "mill": ~ return "pot"
- "harbor": ~ return "beds"
- "roads": ~ return "work"
- "forest": ~ return "beds"
- "well": ~ return "water"
}
~ return "beds"

// Start of every later talk: the day's trust, then their collapse if it has happened.
=== checkin ===
~ daily()
{count("collapsed") > 0 and not carry: -> carry_offer}
->->

=== idle ===
{more_tomorrow and not done_all():
    {~There's another thing I want to show you. Tomorrow. One thing a day, or you'll stop listening to me.|I've got more for you, but it can wait until tomorrow.}
    -> DONE
}
-> talk

// ---- Someone who knows fields: the Builder writes to the Farmer ----

=== farmer_letter ===
~ lesson_day = today
~ wrote_farmer = true
~ temp origin = roll("townstead:farmer", "origin")
You've got a farm going. I keep walking past it. On purpose, I mean.
Can I ask you something? It's not about walls, for once.
+ [Go on.]
+ [Not about walls? Are you feeling well?]
    ~ teased_first = true
    Very funny. I'm allowed other thoughts. I have at least two.
- There's someone I'd like you to meet. A farmer.
{origin == "old_town":
    We grew up two doors apart, back home. They were the first to try anything, and the last to stop talking about it.
- else:
    I met them on the road, years ago. Brilliant, cheerful, and the most impatient person who has ever planted a seed.
}
They had a hard time, a while back. Lost nearly everything.
+ [What happened?]
    That's theirs to tell. They'll tell you, too, if you ask nicely and have an afternoon free.
+ [Did you help them?]
    They'll tell you I did. Don't believe a word of it. They helped themselves. I was just standing nearby.
- I'd like them somewhere they can stay. I think here might be it.
+ [Write to them.]
    ~ act("introduce_farmer")
    I'll do it tonight. If they're anything like they used to be, they'll be here before the ink's dry.
    You're going to like them. You'll hear them before you see them.
+ [Let me think about it.]
    ~ act("introduce_farmer")
    Too late, I'm afraid. I wrote to them yesterday. I had a feeling.
    Meet them first. I think you'll like them.
- -> DONE
