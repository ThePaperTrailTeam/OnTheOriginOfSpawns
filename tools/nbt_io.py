"""Read and write NBT files, as the structure files of Minecraft.

A compound is a dict and a list is a list. Python numbers need a type, so
the module keeps the type of each value in a small class:
Byte, Short, Int, Long, Float, Double, String, and the arrays IntArray,
ByteArray, and LongArray. A plain Python int is an Int, a float is a Float,
and a str is a String. A list keeps the type of its first element.

read(path) and write(path, root, name="") use gzip, as Minecraft does.
"""

import gzip
import struct

END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = range(13)


class Byte(int):
    pass


class Short(int):
    pass


class Int(int):
    pass


class Long(int):
    pass


class Float(float):
    pass


class Double(float):
    pass


class ByteArray(list):
    pass


class IntArray(list):
    pass


class LongArray(list):
    pass


SCALARS = {BYTE: (">b", Byte), SHORT: (">h", Short), INT: (">i", Int), LONG: (">q", Long),
           FLOAT: (">f", Float), DOUBLE: (">d", Double)}


def tag_of(value):
    """Return the tag type of a Python value."""
    for tag, (_, kind) in SCALARS.items():
        if type(value) is kind:
            return tag
    if isinstance(value, bool):
        return BYTE
    if isinstance(value, int):
        return INT
    if isinstance(value, float):
        return FLOAT
    if isinstance(value, str):
        return STRING
    if isinstance(value, ByteArray):
        return BYTE_ARRAY
    if isinstance(value, IntArray):
        return INT_ARRAY
    if isinstance(value, LongArray):
        return LONG_ARRAY
    if isinstance(value, list):
        return LIST
    if isinstance(value, dict):
        return COMPOUND
    raise TypeError(f"no NBT tag for {type(value)}")


class Reader:
    def __init__(self, data):
        self.data = data
        self.at = 0

    def take(self, fmt):
        size = struct.calcsize(fmt)
        value = struct.unpack_from(fmt, self.data, self.at)[0]
        self.at += size
        return value

    def string(self):
        length = self.take(">H")
        text = self.data[self.at:self.at + length].decode("utf-8")
        self.at += length
        return text

    def payload(self, tag):
        if tag in SCALARS:
            fmt, kind = SCALARS[tag]
            return kind(self.take(fmt))
        if tag == STRING:
            return self.string()
        if tag == BYTE_ARRAY:
            return ByteArray(Byte(self.take(">b")) for _ in range(self.take(">i")))
        if tag == INT_ARRAY:
            return IntArray(Int(self.take(">i")) for _ in range(self.take(">i")))
        if tag == LONG_ARRAY:
            return LongArray(Long(self.take(">q")) for _ in range(self.take(">i")))
        if tag == LIST:
            inner = self.take(">b")
            return [self.payload(inner) for _ in range(self.take(">i"))]
        if tag == COMPOUND:
            result = {}
            while True:
                inner = self.take(">b")
                if inner == END:
                    return result
                name = self.string()
                result[name] = self.payload(inner)
        raise ValueError(f"unknown tag {tag}")


def read(path):
    """Return the root compound of a gzip NBT file."""
    with gzip.open(path, "rb") as f:
        reader = Reader(f.read())
    tag = reader.take(">b")
    reader.string()
    return reader.payload(tag)


def encode_string(text):
    raw = text.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def encode(value, tag=None):
    tag = tag_of(value) if tag is None else tag
    if tag in SCALARS:
        return struct.pack(SCALARS[tag][0], value)
    if tag == STRING:
        return encode_string(value)
    if tag in (BYTE_ARRAY, INT_ARRAY, LONG_ARRAY):
        fmt = {BYTE_ARRAY: ">b", INT_ARRAY: ">i", LONG_ARRAY: ">q"}[tag]
        return struct.pack(">i", len(value)) + b"".join(struct.pack(fmt, v) for v in value)
    if tag == LIST:
        inner = tag_of(value[0]) if value else END
        return struct.pack(">bi", inner, len(value)) + b"".join(encode(v, inner) for v in value)
    if tag == COMPOUND:
        out = b""
        for name, item in value.items():
            out += struct.pack(">b", tag_of(item)) + encode_string(name) + encode(item)
        return out + struct.pack(">b", END)
    raise ValueError(f"unknown tag {tag}")


def write(path, root, name=""):
    """Write a root compound to a gzip NBT file."""
    data = struct.pack(">b", COMPOUND) + encode_string(name) + encode(root, COMPOUND)
    # mtime=0 makes the same file each time.
    with open(path, "wb") as raw, gzip.GzipFile(fileobj=raw, mode="wb", mtime=0) as f:
        f.write(data)
