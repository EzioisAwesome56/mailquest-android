# Mailquest: Android Edition
If you don't know what mailquest is, I suggest [visiting the original game](https://github.com/EzioisAwesome56/mailquestjre) first. this readme will barely contain any information anyway
## why tho?
I was bored, plus with android being mostly java based, it was a relatively easy port, the hard part was abstracting the underlying game engine so that it did not rely on AWT like. at all.
## Requirements
You need atleast a device running android 8 to play the game. Android 7 is not supported due to missing java.time.instant, breaking the apache commons lang3 stopwatch. I could've worked around this but thats a lot of effort. sorry.