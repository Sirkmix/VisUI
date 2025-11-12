package VData;

public class HalfFloat {
    private final short halfBits;

    public HalfFloat(short halfBits) {
        this.halfBits = halfBits;
    }

    public HalfFloat(float value) {
        this.halfBits = floatToHalfBits(value);
    }

    public float toFloat() {
        return halfToFloat(halfBits);
    }

    public short getRawBits() {
        return halfBits;
    }

    @Override
    public String toString() {
        return Float.toString(toFloat());
    }

    // Convert float (32-bit) to half-float bits (16-bit)
    private short floatToHalfBits(float value) {
        int intBits = Float.floatToIntBits(value);
        int sign = (intBits >> 16) & 0x8000;
        int exponent = ((intBits >> 23) & 0xff) - 127 + 15;
        int mantissa = intBits & 0x7fffff;

        if (exponent <= 0) {
            if (exponent < -10) {
                return (short) sign; // too small becomes zero
            }
            mantissa |= 0x800000;
            int t = 14 - exponent;
            mantissa = mantissa >> t;
            return (short) (sign | (mantissa >> 13));
        } else if (exponent == 0xff - (127 - 15)) {
            if (mantissa == 0) {
                return (short) (sign | 0x7c00); // Inf
            } else {
                return (short) (sign | 0x7c00 | (mantissa >> 13)); // NaN
            }
        } else if (exponent > 30) {
            return (short) (sign | 0x7c00); // Overflow => Inf
        }

        return (short) (sign | (exponent << 10) | (mantissa >> 13));
    }

    // Convert half-float bits (16-bit) to float (32-bit)
    private float halfToFloat(short h) {
        int s = (h >> 15) & 0x00000001;
        int e = (h >> 10) & 0x0000001f;
        int f = h & 0x000003ff;

        int result;
        if (e == 0) {
            if (f == 0) {
                result = s << 31;
            } else {
                while ((f & 0x00000400) == 0) {
                    f <<= 1;
                    e -= 1;
                }
                e += 1;
                f &= ~0x00000400;
                result = (s << 31) | ((e + 112) << 23) | (f << 13);
            }
        } else if (e == 31) {
            result = (s << 31) | 0x7f800000 | (f << 13);
        } else {
            result = (s << 31) | ((e + 112) << 23) | (f << 13);
        }

        return Float.intBitsToFloat(result);
    }
}
