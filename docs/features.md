# Every feature, in full

The README is the Plugin Hub page and says what the plugin does in a few lines. This is every rule
behind the card, monster by monster. OSRS Map Companion's *Drop luck* follows the same rules, so a
change to one is a change to both.

## Drop luck

See how lucky or dry you are on the monster you are killing, with sourced drop odds, a dry-streak
comparison and the chance over your next kills. Each drop shows its rate as the wiki prints it, and
**Any unique** adds up the ones the wiki lists as the monster's uniques, the pet and the tertiaries
(a jar, a curved bone) apart: Nex's six uniques are 1 in 43, plus 10% as her MVP. The
card opens on it, since a dry spell at a boss is felt across its whole table. A monster whose page
lists no uniques, such as the Kraken, has no Any unique, and its card opens on a drop. A drake's,
a wyrm's or a hydra's uniques are all better on a Slayer task, so their Any unique has both rates,
1 in 1,019 off task and 1 in 204 on for a drake. The verdict, what you have had, your kills since the
last one and the chance over the next hundred open right under the drop they are about: press another
drop and they open under that one. A drop you have had more or less often than most
players would have wears a chip, from **Very lucky** to **Very dry**; a usual count wears none.
**All monsters** opens your recorded history: each monster with pictures of its drops and how many of
each you have had. For a raid these are its rewards, without its Any unique.
A boss icon or the game's own picture of the monster appears beside its name, here and on the card,
where there is one. A monster the game has no picture of, such as a fire giant, is its name alone.
The line under the list counts a single activity in its own units, such as chests. Mixed activities
count as attempts, and a Royal Titans fight is one, though it shows under the titan and under *Royal
Titans*. **Back** on the current monster returns to it. Without one, use **Close**.

A **Dry now** chip is about the drop outlined in its colour, and a monster with several drops
needs a longer wait to earn one. Any unique is judged on its own wait as well, so a monster the card
calls dry right now carries the chip too, its commonest unique outlined for it. Pin a drop and its
monster is judged on that drop alone, and the pin's own row over the list wears the same chip. A
table longer than ten rows, such as Barrows' 24 pieces, shows its first eight and the selected and
pinned drops, then **Show all**; the card of another monster opens folded again.
Press the monster's name, or the arrow beside it, to fold the card down to its verdict and the drop
it is about; it stays as you left it, and a monster opened from **All
monsters** opens in full.
A pet counts from the game's own message, against the kill it came with. A set that falls a piece
at a time — the brimstone ring, the noxious halberd — is one row, whichever piece fell. A boss
that hands its drops out by damage — Callisto, Venenatis, Vet'ion, the Hueycoatl, Nex, Yama — counts a
kill shared with others as your share of it, your damage over everyone's, and Nex's MVP keeps her
10% bonus; their pets, but for Nexling and Huberte, and every drop at other group bosses count
only the kills nobody else hit. A Yama fight a contract was
spent on is not counted, since its reward was guaranteed. A Royal Titan counts when you loot it,
not when you take pages or sacrifice, and its crown counts your share of a duo. Bran is rolled once
a fight, whichever titan you loot, so it is its own monster, **Royal Titans**, counting every fight
you fought alone and looted or took pages from. A fight you sacrifice is not counted: it doubles
the pet's chance, and the plugin cannot tell it from the rest. A Barrows chest
counts when all six brothers died first, and a Doom of Mokhaiotl run counts when you claim it, worth every delve it went
through. The Gauntlet's chest counts as a kill of its Hunllef, and the Grotesque Guardians count
under their own name though their loot arrives as Dusk's. A Tempoross or Wintertodt search counts
as one search, and a Big-search as five, read from the game's count of rewards left; a Wintertodt
supply crate does not count. A Chambers of Xeric or Tombs of Amascut raid counts when you search
the chest, each worth its own chance: your points over the team's, the team's points, and for the
Tombs the raid level. A raid row reads *Depends on points* until a raid is counted, then the average
rate of the raids you did. A Chambers raid is read at its end, so a raid the plugin missed the end of
is not counted; a Tombs team raid counts only with the Tombs of Amascut plugin on, which shares the
team's points, and the first team raid it misses in a session says so in chat. Theatre of Blood is not counted: its points never reach the client.
A destroyed Araxxor corpse is not a kill,
and a lizardman shaman in the Chambers of Xeric is not counted. An awakened Desert Treasure II
boss is its own monster, at three times the unique odds, and a fight in the quest is not counted.
A vestige counts each of the three steps the game shows — a gold ring, two, then the vestige — as
one drop of its progress.
Optional chat lines report your luck when a drop lands, as *Drop luck in chat* in RuneLite's
settings for this plugin. While OSRS Map Companion is running with its own chat line on, this plugin
leaves the line to it, so a drop is announced once.

## While you kill

A box over the game shows the kills since the last drop the card leads with: the pinned drop, else
Any unique, else the first. It is amber when that wait is dry and red when very dry, as the card
colours it, and its tooltip says how it compares with other players. It shows only while the last
kill was in the past ten minutes and that monster has a rated drop, and *On-screen box* in
RuneLite's settings for this plugin turns it off. While OSRS Map Companion is running with its own
box on, only that one shows.

### Keeping your history

If a read fails, the plugin tries again. If it still cannot read the log, it pauses counting
and shows a warning. Kills during that pause are not reconstructed. It checks again every
30 seconds. If the stored text is damaged, choosing **Forget kill log** keeps a recovery
copy of the damaged text in that character's settings before clearing the log. A normal
reset cannot be undone. Switching characters or logging out cancels an open confirmation.

Failed saves stay in memory under the original character and are retried. Keep the client
open until the warning clears. An update still unsaved when the process exits can be lost.

The log keeps up to 300 monsters for each character. When it is full, the monster killed
longest ago makes room, starting with those that have no known odds and gave you nothing
worth keeping. The pinned monster and the one you just killed always stay.

## Your history from the companion

The first time this plugin reads a character, it copies the companion's kill log, pinned drop and
Kourend diary reading for that character, if the companion has them, into its own settings. It reads
the companion's settings and never writes them. It looks once per character: a log you forget here
stays forgotten, and kills the companion counts afterwards are not copied again. A chat line says
once that the history came across. Kills an older log kept under *Dusk* move to the Grotesque
Guardians. Their drops are watched from your first kill after that, so no wait is claimed for
kills whose drops were not counted.

It works the other way too: OSRS Map Companion starts a character it has no log for from a copy of
this plugin's, once.

## On osrs-map.com

Drop Luck talks to no server. To see your luck on the website, run OSRS Map Companion and share loot
there. It sends the log it keeps itself, under its own loot and pet settings.
