# ToggleSprint icon

## The icon

`docs/icon/icon.png` is the current icon. Its SHA-256 is `6c082fede726e89e94eb1200fc338d07aed7961aa161ac91ea7de763e70aafc0`.

## Making the icon

The icon is a headless Blender Cycles render. Its regeneration reads only toggle-sprint-2.py, recreate.py and sources/toggle-sprint-01.blend. The committed output scene or metadata is kept when the render writes one. Files for rejected candidates, earlier icons, capture harnesses, verification runs and duplicate round-3 copies were removed because this render does not read them.

## Regenerating

```sh
cd docs/icon/provenance && nix shell nixpkgs#blender --command blender --background -noaudio --threads 2 --python-exit-code 1 --python toggle-sprint-2.py
```

Compare the regenerated pixels with the committed icon. Blender renders in this repository were run headless on CPU.
