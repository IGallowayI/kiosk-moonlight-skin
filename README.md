# Moonlight voice skin for Kiosk Satellite

A voice skin for [Kiosk Satellite](https://kiosksatellite.com/): warm, friendly and a little playful.

![The skin answering a question](assets/voice-skin.png)

On one side is the moon, and she has a face.

- **Resting:** she blinks now and then and drifts gently, with a few stars for company.
- **Listening:** her eyes open wide and rings of light ripple out from her with your voice.
- **Thinking:** she glances up and away while stars circle her.
- **Speaking:** her mouth moves with the answer's own loudness, and the ripples turn to gold.

On the other side is the conversation: what you said, the answer as it arrives, and the actions that were taken.

It draws both overlay modes, full screen and docked, in light and dark, and follows Voice Satellite's
Appearance settings: Theme, Text size and Reactive activity bar. The backdrop stays nearly opaque unless you
turn off **Solid backdrop** in the plugin's settings, after which it follows Background too. It is designed
for landscape screens.

The name is a nod to Luna, the wake word of the assistant it was drawn for. It works with any wake word.

## Who is speaking

The skin can show the speaker's name under the moon and colour her glow for them. The name comes straight
from Voice Match on the kiosk, so there is no sensor to choose and nothing to set per kiosk. It needs Ground
Control with Voice Match and **Show who is talking** on, and Kiosk Satellite 2026.12.20 or later.
Recognised speakers get moonlight gold, one person of your choice gets a rose glow, and anyone
unrecognised is shown as a guest in silver. She gives each person she recognises a quick smile.

## Seasonal touches

From 25 November to 1 January she dresses for Christmas: a Santa hat and gentle snowfall. Set **Seasonal
touches** to Off to keep her plain, or to Christmas to have it all year.

## Install

In Kiosk Satellite, open **Settings > Plugin Manager > Add plugin** and enter this repository's address. Review
it, choose **Trust and install**, then enable it. Pick **Moonlight** under **Voice Satellite > Appearance** for
the assistant that should use it.

## What it can access

The plugin declares `overlay`, `host.read`, `voice.skin`, `voice.text` and `voice.match`. It reads the voice turn's state,
level and text from Kiosk Satellite, and the name of whoever Voice Match recognised. It
changes nothing in Home Assistant, makes no network connections of its own and stores nothing.

Kiosk Satellite plugins are not sandboxed, so read the source before you trust any plugin, this one included.
It is three short files under `src/`.

The motion measures the voice against its own recent loudest level, so a quiet microphone still moves her.
Turn on **Reactive activity bar** in Voice Satellite, or nothing moves with the voice.

## Building

`python3 tools/build.py` with JDK 17 or newer and an Android SDK. Pushes build a test ZIP through GitHub
Actions, and publishing a release attaches the installable package.

## Licence

Apache-2.0. The `sdk/` and `tools/` folders come from the
[Kiosk Satellite plugin template](https://github.com/jxlarrea/kiosk-satellite-plugins), also Apache-2.0.
