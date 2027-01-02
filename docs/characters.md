# Characters

Femme is built in. Others come in with **Settings > Models > Add a model**, on Linux and Android. Choose one and press **Save**; each has their own conversation, mood, memory and music.

You can add:

- a `.model3.json` of a Live2D model, with its files next to it (on Android as a zip)
- a `.zip` with such a model, and with the two files below if you like

Models made for Cubism 3 to 5.2 work (`.moc3`). Cubism 2 (`.moc`), files of the Cubism Editor (`.cmo3`) and other kinds such as `.vrm` don't.

On Linux this needs `zenity` or `kdialog`. Only add models that you may use.

**Remove** takes away the files of a character who isn't in the window. The conversation stays in case they come back. Adding a character with the same name again replaces the files and keeps the conversation, and the persona too unless the new files bring one.

## The folder

Everyone has a folder in `~/.local/share/femme/characters`. What is missing is written when they are added, so this is also where to change them. A zip of such a folder is a character to share.

| File | What is in it |
| --- | --- |
| `character.json` | who they are, see below |
| `persona.md` | how they talk and when they make which face, in your words |
| the model | `.model3.json` and its files |
| `music.wav` | their music, next to the model; without it there is a quiet loop |

```json
{
  "name": "Ann",
  "model": "Ann.model3.json",
  "calls_you": "Captain",
  "about": "the navigator of an airship",
  "place": "the bridge",
  "drinks": false,
  "faces": {
    "happy": ["smile", "laugh"],
    "sad": ["cry"],
    "angry": ["angry"],
    "shy": ["blush"],
    "surprised": ["shock"],
    "unsure": ["doubt"],
    "sleepy": ["tired"],
    "slight": ["smile"]
  }
}
```

Only `model` is needed. `faces` are names of the model's expressions, the usual one first; `slight` ones change the mood less. A mood that is left out is guessed from the names, such as `smile` or `Angry`. Models whose expressions have names like `exp_01` need `faces`, and a line in `persona.md` about what each one shows. `drinks` is for those who get tipsy with you, as Femme does.

Changes to these files show after the next start.

## Models

Head, body and eyes follow the usual Live2D parameters (`ParamAngleX`, `ParamEyeBallX`, `ParamMouthOpenY` and so on). What a click touches goes by the names of the parts, such as `hair_front`, `ear_L` or `tail`, and otherwise by where the face is.
