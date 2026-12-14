# Art guidelines

These rules are for each gene mark, gene model, and texture of the mod.
Use them for new art, and use them as the checklist of the art review in
the beta stage.
Code makes all art of the mod.

## Follow the original texture

- A mark must look as if the vanilla artist drew it.
  A player must not see where the vanilla texture stops and the mark starts.
- Take the colors of a mark from the vanilla texture of the mob.
  Shift the hue and the value of those colors.
  Do not add a new color when a color of the texture is near it.
- Keep the noise of the texture.
  Vanilla fur, skin, and stone have a pattern of light and dark pixels.
  A mark keeps that pattern and changes its colors.
  Do not paint a flat area of one color.
- Follow the light of the texture.
  Vanilla textures are lighter at the top and darker at the bottom and in the
  folds.
  A mark uses the same direction of light.
- Follow the lines of the texture: the direction of the fur, the seams of the
  plates, the edges of the face.
  A stripe or a scar follows these lines, or crosses them on purpose.
- Make the edge of a mark soft where the original has soft edges.
  Use one or two pixels of blend color between the mark and the original.
  Use a hard edge only for a hard thing, such as a plate, a crack, or a scar.
- Do not use pure black or pure white.
  Vanilla uses dark and light colors with a hue.
- Shade with a hue shift: darker colors move toward blue or purple, lighter
  colors move toward yellow.
  Do not shade by only darkening the color.
- A mark that crosses the edge of a face continues on the next face, so it
  does not stop at a seam of the model.

## Read at game scale

- Check each mark at the size that a player sees: 8, 16, and 32 blocks away.
  A mark that reads only in a close-up is not done.
- Use contrast of value before contrast of hue.
  Check the mark in grayscale. If it disappears, change its value.
- Use 3 or 4 shades for a mark. More shades look like noise at game scale.
- Use an outline only where the vanilla texture uses one.
- Keep the face readable. A mark must not hide the eyes, unless the gene
  changes the eyes.

## Gene models

- Use the texel size of vanilla: 1 pixel of texture for each 1/16 of a block.
  Do not mix sizes of pixels on one mob.
- Keep the proportions of the vanilla mob.
  A model adds to the shape of the mob. It does not replace the shape.
- Attach each part to the correct bone, so that it moves with the mob.
  No part floats, and no part goes through the body where it shows.
- No two faces are at the same place. This stops flicker.
- Shade the faces of a model with the same light as the body of the mob.
- Put no model in the mouth. Draw no claws and no nails.

## Check the whole mob

- Check the mob with each mark alone, and with the 5 genes of a family
  together.
  Five marks together must still look like one mob, not a collage.
- Check each color variant of the mob, for example each llama, panda, wolf,
  and rabbit color.
- Check the mob in motion: walk, attack, wing flaps, and the swim.
- Check the mob in the day, at night, under a torch, and in water.
  Use a glow only for a thing that gives light.
- Check the angry texture and each other texture state of the mob.
- Check the baby rule: a baby shows no marks, or it has its own art.
- The same kind of thing looks the same on all species.
  For example, scars, frost, and rust use the same style on each mob.

## Review method

- Compare each gene with the vanilla mob, side by side, at game scale and in
  a close-up.
- Give each gene one of three results: keep, fix, or remake.
- Remake a gene that fails one rule of "Follow the original texture".
- Make the previews again after each change, and check them again.
