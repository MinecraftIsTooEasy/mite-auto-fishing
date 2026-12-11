# AutoFishing for MITE (FML 3.x)

Automatically casts, reels in catches and casts again.

## Usage

Hold Ctrl and right-click with a fishing rod to toggle automatic fishing.

Keep spare rods in your inventory. While holding a rod, players automatically switch to a usable spare between casts. Selecting another item pauses fishing.

With Carpet installed, spawn a fake using `/player spawn <name>`, then give it rods and bait. It automatically equips rods from its inventory. When Carpet's automatic feeding is enabled, it eats between casts and resumes afterward. Update both mods together.

Fishing pauses while anyone has the fake's inventory open and resumes when the last viewer closes it.

Carpet's commanded player actions also pause automatic fishing until they finish or are stopped.

## Configuration

Edit `config/AutoFishing.json`, or use ModMenu:

* **Preserve the last durability point** (`autofishing.preserveLastDurability`): default `true`. Prevents casting or reeling when it could consume the rod's final durability point.

With protection enabled, spare rods must have more than 1 durability left. Fishing waits when no usable rod remains. If reeling would consume the rod's last durability point, automatic reeling pauses; reel in manually or disable protection to continue.

In multiplayer, the server's setting applies. Stop the server before editing its configuration, then restart it.

## Installation

Install on both client and server with ManyLib 2.3.0 or later and RustedIronCore 1.6.0 or later. Carpet and ModMenu are optional.
