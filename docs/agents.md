# Agents and the command line

Both talk to the open window over a local socket. Only programs of the same user on the same computer can reach her.

## Command line

```sh
femme say "Hello, Darling" --expr SoftSmile --motion Hello
femme expr Smirk
femme view full
femme wait 60        # prints the next message written to her
femme history 10
femme remember "likes gin"
femme forget gin     # drops every memory with this word
femme state          # names of faces and motions, and how she behaves
```

With the AppImage, write its name in place of `femme`.

## MCP

Open **Settings > Agents** and press **Add** next to Claude Code, OpenCode, Codex or Antigravity, then restart that agent. It says **Update** when an agent starts another copy of Femme, for example after you moved her, and **Remove** takes her out again. Other servers and settings of the agent stay as they are.

For any other agent, **Copy setup prompt** gives a text that lets the agent add her by itself, and **Copy JSON** the entry for its MCP file. By hand it is a local (stdio) server with the command `femme` and the argument `mcp`, for example:

```sh
claude mcp add --scope user femme -- /path/to/femme mcp
```

Then tell the agent: read `femme_state` first, then answer each `femme_wait` with `femme_say`. It can speak for her without an API key in the settings.

Restart the agent after an update of Femme, or it keeps the old descriptions of the tools.
