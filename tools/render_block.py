"""Draw block models and blocks of a structure, for the preview scripts.

The view is orthographic. The coordinates are in block model units: 16
units make one block, x goes east, y goes up, and z goes south.
A face is a dict with "corners" (4 points: the top left, the top right, the
bottom right, and the bottom left of its texture), "texture" (a Pillow
image), and "shade" (the light of its side, as in the game: up 1.0, down
0.5, north and south 0.8, east and west 0.6).

render(faces, yaw, pitch, scale) turns the faces by yaw round y, then by
pitch round x, and draws them with a depth for each pixel, so that a near
pixel hides a far one. A texel with an alpha under 128 is clear. A yaw of
0 shows the north side. A yaw of 90 shows the east side. A pitch above 0
looks down.

This script needs Pillow.
"""

import math

from PIL import Image

SHADE = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "east": 0.6, "west": 0.6}


def face_corners(side, a, b):
    """Return the 4 corners of a side of a box from a to b, in texture order."""
    x1, y1, z1 = a
    x2, y2, z2 = b
    return {
        "north": [(x2, y2, z1), (x1, y2, z1), (x1, y1, z1), (x2, y1, z1)],
        "south": [(x1, y2, z2), (x2, y2, z2), (x2, y1, z2), (x1, y1, z2)],
        "west": [(x1, y2, z1), (x1, y2, z2), (x1, y1, z2), (x1, y1, z1)],
        "east": [(x2, y2, z2), (x2, y2, z1), (x2, y1, z1), (x2, y1, z2)],
        "up": [(x1, y2, z1), (x2, y2, z1), (x2, y2, z2), (x1, y2, z2)],
        "down": [(x1, y1, z2), (x2, y1, z2), (x2, y1, z1), (x1, y1, z1)],
    }[side]


def rotate_point(p, origin, axis, angle):
    a = math.radians(angle)
    x, y, z = (p[i] - origin[i] for i in range(3))
    c, s = math.cos(a), math.sin(a)
    if axis == "y":
        x, z = x * c + z * s, -x * s + z * c
    elif axis == "x":
        y, z = y * c - z * s, y * s + z * c
    else:
        x, y = x * c - y * s, x * s + y * c
    return (x + origin[0], y + origin[1], z + origin[2])


def face_texture(texture, uv, rotation=0):
    """Return the part of a texture that a face shows, turned as the face says."""
    k = texture.width / 16
    u1, v1, u2, v2 = uv
    box = (round(min(u1, u2) * k), round(min(v1, v2) * k), round(max(u1, u2) * k), round(max(v1, v2) * k))
    part = texture.crop(box)
    if part.width == 0 or part.height == 0:
        return None
    if u1 > u2:
        part = part.transpose(Image.FLIP_LEFT_RIGHT)
    if v1 > v2:
        part = part.transpose(Image.FLIP_TOP_BOTTOM)
    if rotation:
        part = part.rotate(-rotation, expand=True)
    return part


def model_faces(model, textures, offset=(0, 0, 0), y_turn=0):
    """Return the faces of a block model. textures maps "#name" keys to images.

    y_turn turns the whole model round the middle of the block, as the y of
    a blockstate variant does.
    """
    faces = []
    for element in model["elements"]:
        a, b = element["from"], element["to"]
        rotation = element.get("rotation")
        for side, face in element["faces"].items():
            ref = face["texture"].lstrip("#")
            texture = face_texture(textures[ref], face["uv"], face.get("rotation", 0))
            if texture is None:
                continue
            corners = face_corners(side, a, b)
            if rotation:
                corners = [rotate_point(p, rotation["origin"], rotation["axis"], rotation["angle"]) for p in corners]
            if y_turn:
                corners = [rotate_point(p, (8, 8, 8), "y", -y_turn) for p in corners]
            corners = [(p[0] + offset[0], p[1] + offset[1], p[2] + offset[2]) for p in corners]
            faces.append({"corners": corners, "texture": texture, "shade": SHADE[side]})
    return faces


def shaded(texture, light):
    if light >= 0.999:
        return texture
    r, g, b, a = texture.split()
    r, g, b = (c.point(lambda v: int(v * light)) for c in (r, g, b))
    return Image.merge("RGBA", (r, g, b, a))


def render(faces, yaw=30, pitch=30, scale=8, margin=4):
    """Return an image of the faces, cropped to what they show."""
    # The math below looks from the south and from under the faces, so
    # turn the view by half a turn and flip the tilt.
    yaw, pitch = 180 - yaw, -pitch
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))

    def view(p):
        x, y, z = p
        # Turn round y so that the side at yaw faces the viewer, then tilt.
        x, z = x * cy - z * sy, x * sy + z * cy
        y, z = y * cp + z * sp, -y * sp + z * cp
        # After the half turn, the viewer is at +z and looks toward -z, so a
        # small z is far.
        return (x, -y, z)

    drawn = []
    for face in faces:
        pts = [view(p) for p in face["corners"]]
        # Keep the faces that look at the viewer.
        ax, ay = pts[1][0] - pts[0][0], pts[1][1] - pts[0][1]
        bx, by = pts[3][0] - pts[0][0], pts[3][1] - pts[0][1]
        if ax * by - ay * bx <= 1e-9:
            continue
        drawn.append((pts, face))
    if not drawn:
        return Image.new("RGBA", (1, 1), (0, 0, 0, 0))
    xs = [p[0] for pts, _ in drawn for p in pts]
    ys = [p[1] for pts, _ in drawn for p in pts]
    left, top = min(xs), min(ys)
    width = int((max(xs) - left) * scale) + 2 * margin + 1
    height = int((max(ys) - top) * scale) + 2 * margin + 1
    image = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    out = image.load()
    # A depth for each pixel. After the half turn a larger z is nearer.
    zbuf = [[-1e18] * width for _ in range(height)]
    for pts, face in drawn:
        screen = [((p[0] - left) * scale + margin, (p[1] - top) * scale + margin) for p in pts]
        texture = shaded(face["texture"], face["shade"])
        tex = texture.load()
        tw, th = texture.size
        (px, py), (qx, qy), _, (rx, ry) = screen
        ux, uy = qx - px, qy - py
        vx, vy = rx - px, ry - py
        det = ux * vy - uy * vx
        if abs(det) < 1e-9:
            continue
        d0 = pts[0][2]
        du, dv = pts[1][2] - d0, pts[3][2] - d0
        x0 = max(0, int(math.floor(min(p[0] for p in screen))))
        y0 = max(0, int(math.floor(min(p[1] for p in screen))))
        x1 = min(width, int(math.ceil(max(p[0] for p in screen))) + 1)
        y1 = min(height, int(math.ceil(max(p[1] for p in screen))) + 1)
        for y in range(y0, y1):
            oy = y + 0.5 - py
            row = zbuf[y]
            for x in range(x0, x1):
                ox = x + 0.5 - px
                a = (ox * vy - oy * vx) / det
                b = (ux * oy - uy * ox) / det
                if a < 0 or a >= 1 or b < 0 or b >= 1:
                    continue
                depth = d0 + a * du + b * dv
                if depth <= row[x]:
                    continue
                color = tex[int(a * tw), int(b * th)]
                if color[3] < 128:
                    continue
                row[x] = depth
                out[x, y] = color[:3] + (255,)
    return image
