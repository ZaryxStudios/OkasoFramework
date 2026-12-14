package com.zaryxstudios.okaso.scripting.model;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ScriptFunctionRegistry {

    private static final Map<String, ScriptFunction> FUNCTIONS = new ConcurrentHashMap<>();

    static {
        registerTrigonometry();
        registerLogsAndRoots();
        registerRoundingAndClamping();
        registerEasings();
        registerWavesAndNoise();
        registerInterpolationGeometryStats();
    }

    private ScriptFunctionRegistry() {
    }

    public static void register(String name, ScriptFunction function) {
        if (name != null && function != null) {
            FUNCTIONS.put(name.toLowerCase(), function);
        }
    }

    public static ScriptFunction get(String name) {
        return name == null ? null : FUNCTIONS.get(name.toLowerCase());
    }

    public static boolean has(String name) {
        return name != null && FUNCTIONS.containsKey(name.toLowerCase());
    }

    public static int size() {
        return FUNCTIONS.size();
    }

    private static double arg(double[] args, int index, double def) {
        return args != null && index < args.length ? args[index] : def;
    }

    private static double safeDiv(double a, double b) {
        return Math.abs(b) < 1e-12 ? 0.0 : a / b;
    }

    private static double clamp01(double t) {
        return Math.max(0.0, Math.min(1.0, t));
    }

    private static void registerTrigonometry() {
        register("asin", a -> Math.asin(Math.max(-1.0, Math.min(1.0, arg(a, 0, 0.0)))));
        register("acos", a -> Math.acos(Math.max(-1.0, Math.min(1.0, arg(a, 0, 0.0)))));
        register("atan", a -> Math.atan(arg(a, 0, 0.0)));
        register("sinh", a -> Math.sinh(arg(a, 0, 0.0)));
        register("cosh", a -> Math.cosh(arg(a, 0, 0.0)));
        register("tanh", a -> Math.tanh(arg(a, 0, 0.0)));
        register("asinh", a -> {
            double x = arg(a, 0, 0.0);
            return Math.log(x + Math.sqrt(x * x + 1.0));
        });
        register("acosh", a -> {
            double x = Math.max(1.0, arg(a, 0, 1.0));
            return Math.log(x + Math.sqrt(x * x - 1.0));
        });
        register("atanh", a -> {
            double x = Math.max(-0.999999, Math.min(0.999999, arg(a, 0, 0.0)));
            return 0.5 * Math.log((1.0 + x) / (1.0 - x));
        });
        register("sec", a -> safeDiv(1.0, Math.cos(arg(a, 0, 0.0))));
        register("csc", a -> safeDiv(1.0, Math.sin(arg(a, 0, 0.0))));
        register("cot", a -> safeDiv(1.0, Math.tan(arg(a, 0, 0.0))));
        register("versin", a -> 1.0 - Math.cos(arg(a, 0, 0.0)));
        register("coversin", a -> 1.0 - Math.sin(arg(a, 0, 0.0)));
        register("haversin", a -> {
            double s = Math.sin(arg(a, 0, 0.0) * 0.5);
            return s * s;
        });
        register("exsec", a -> safeDiv(1.0, Math.cos(arg(a, 0, 0.0))) - 1.0);
        register("hypot", a -> Math.hypot(arg(a, 0, 0.0), arg(a, 1, 0.0)));
        register("wrapdeg", a -> {
            double d = arg(a, 0, 0.0) % 360.0;
            return d < 0.0 ? d + 360.0 : d;
        });
    }

    private static void registerLogsAndRoots() {
        register("log", a -> {
            double x = arg(a, 0, 1.0);
            return x <= 0.0 ? 0.0 : Math.log(x);
        });
        register("log10", a -> {
            double x = arg(a, 0, 1.0);
            return x <= 0.0 ? 0.0 : Math.log10(x);
        });
        register("log2", a -> {
            double x = arg(a, 0, 1.0);
            return x <= 0.0 ? 0.0 : Math.log(x) / Math.log(2.0);
        });
        register("exp", a -> Math.exp(arg(a, 0, 0.0)));
        register("exp2", a -> Math.pow(2.0, arg(a, 0, 0.0)));
        register("expm1", a -> Math.expm1(arg(a, 0, 0.0)));
        register("log1p", a -> {
            double x = arg(a, 0, 0.0);
            return x <= -1.0 ? 0.0 : Math.log1p(x);
        });
        register("cbrt", a -> Math.cbrt(arg(a, 0, 0.0)));
        register("sq", a -> {
            double x = arg(a, 0, 0.0);
            return x * x;
        });
        register("cube", a -> {
            double x = arg(a, 0, 0.0);
            return x * x * x;
        });
        register("inv", a -> safeDiv(1.0, arg(a, 0, 0.0)));
        register("pow10", a -> Math.pow(10.0, arg(a, 0, 0.0)));
    }

    private static void registerRoundingAndClamping() {
        register("trunc", a -> {
            double x = arg(a, 0, 0.0);
            return x < 0.0 ? Math.ceil(x) : Math.floor(x);
        });
        register("frac", a -> {
            double x = arg(a, 0, 0.0);
            return x - Math.floor(x);
        });
        register("rint", a -> Math.rint(arg(a, 0, 0.0)));
        register("saturate", a -> clamp01(arg(a, 0, 0.0)));
        register("wrap", a -> {
            double x = arg(a, 0, 0.0);
            double min = arg(a, 1, 0.0);
            double max = arg(a, 2, 1.0);
            double range = max - min;
            if (Math.abs(range) < 1e-12) {
                return min;
            }
            double mod = (x - min) % range;
            return mod < 0.0 ? mod + range + min : mod + min;
        });
        register("mirror", a -> {
            double t = arg(a, 0, 0.0) % 2.0;
            if (t < 0.0) {
                t += 2.0;
            }
            return t <= 1.0 ? t : 2.0 - t;
        });
        register("step", a -> arg(a, 1, 0.0) >= arg(a, 0, 0.0) ? 1.0 : 0.0);
        register("pulse", a -> {
            double edge0 = arg(a, 0, 0.0);
            double edge1 = arg(a, 1, 1.0);
            double x = arg(a, 2, 0.0);
            return (x >= edge0 && x <= edge1) ? 1.0 : 0.0;
        });
        register("box", a -> {
            double x = arg(a, 0, 0.0);
            double center = arg(a, 1, 0.5);
            double width = arg(a, 2, 0.5);
            return Math.abs(x - center) <= width * 0.5 ? 1.0 : 0.0;
        });
        register("deadzone", a -> {
            double x = arg(a, 0, 0.0);
            double threshold = Math.abs(arg(a, 1, 0.1));
            return Math.abs(x) < threshold ? 0.0 : x;
        });
        register("snap", a -> {
            double x = arg(a, 0, 0.0);
            double step = arg(a, 1, 1.0);
            return Math.abs(step) < 1e-12 ? x : Math.round(x / step) * step;
        });
        register("quantize", a -> {
            double x = clamp01(arg(a, 0, 0.0));
            double levels = Math.max(1.0, arg(a, 1, 4.0));
            return Math.floor(x * levels) / levels;
        });
        register("neg", a -> -Math.abs(arg(a, 0, 0.0)));
        register("pos", a -> Math.max(0.0, arg(a, 0, 0.0)));
    }

    private static void registerEasings() {
        register("easeinquad", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t * t;
        });
        register("easeoutquad", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return 1.0 - (1.0 - t) * (1.0 - t);
        });
        register("easeinoutquad", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t < 0.5 ? 2.0 * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 2.0) * 0.5;
        });
        register("easeincubic", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t * t * t;
        });
        register("easeoutcubic", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return 1.0 - Math.pow(1.0 - t, 3.0);
        });
        register("easeinoutcubic", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t < 0.5 ? 4.0 * t * t * t : 1.0 - Math.pow(-2.0 * t + 2.0, 3.0) * 0.5;
        });
        register("easeinquart", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t * t * t * t;
        });
        register("easeoutquart", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return 1.0 - Math.pow(1.0 - t, 4.0);
        });
        register("easeinoutquart", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t < 0.5 ? 8.0 * Math.pow(t, 4.0) : 1.0 - Math.pow(-2.0 * t + 2.0, 4.0) * 0.5;
        });
        register("easeinquint", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return Math.pow(t, 5.0);
        });
        register("easeoutquint", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return 1.0 - Math.pow(1.0 - t, 5.0);
        });
        register("easeinoutquint", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t < 0.5 ? 16.0 * Math.pow(t, 5.0) : 1.0 - Math.pow(-2.0 * t + 2.0, 5.0) * 0.5;
        });
        register("easeinsine", a -> 1.0 - Math.cos(clamp01(arg(a, 0, 0.0)) * Math.PI * 0.5));
        register("easeoutsine", a -> Math.sin(clamp01(arg(a, 0, 0.0)) * Math.PI * 0.5));
        register("easeinoutsine", a -> -(Math.cos(Math.PI * clamp01(arg(a, 0, 0.0))) - 1.0) * 0.5);
        register("easeinexpo", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t == 0.0 ? 0.0 : Math.pow(2.0, 10.0 * t - 10.0);
        });
        register("easeoutexpo", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t == 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * t);
        });
        register("easeinoutexpo", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            if (t == 0.0 || t == 1.0) {
                return t;
            }
            return t < 0.5 ? Math.pow(2.0, 20.0 * t - 10.0) * 0.5 : (2.0 - Math.pow(2.0, -20.0 * t + 10.0)) * 0.5;
        });
        register("easeincirc", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return 1.0 - Math.sqrt(Math.max(0.0, 1.0 - t * t));
        });
        register("easeoutcirc", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return Math.sqrt(Math.max(0.0, 1.0 - Math.pow(t - 1.0, 2.0)));
        });
        register("easeinoutcirc", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return t < 0.5
                    ? (1.0 - Math.sqrt(Math.max(0.0, 1.0 - Math.pow(2.0 * t, 2.0)))) * 0.5
                    : (Math.sqrt(Math.max(0.0, 1.0 - Math.pow(-2.0 * t + 2.0, 2.0))) + 1.0) * 0.5;
        });
        register("easeinback", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            double c1 = 1.70158;
            double c3 = c1 + 1.0;
            return c3 * t * t * t - c1 * t * t;
        });
        register("easeoutback", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            double c1 = 1.70158;
            double c3 = c1 + 1.0;
            return 1.0 + c3 * Math.pow(t - 1.0, 3.0) + c1 * Math.pow(t - 1.0, 2.0);
        });
        register("easeinoutback", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            double c1 = 1.70158;
            double c2 = c1 * 1.525;
            return t < 0.5
                    ? (Math.pow(2.0 * t, 2.0) * ((c2 + 1.0) * 2.0 * t - c2)) * 0.5
                    : (Math.pow(2.0 * t - 2.0, 2.0) * ((c2 + 1.0) * (t * 2.0 - 2.0) + c2) + 2.0) * 0.5;
        });
    }

    private static void registerWavesAndNoise() {
        register("sinewave", a -> Math.sin(arg(a, 0, 0.0) * Math.PI * 2.0));
        register("squarewave", a -> {
            double phase = arg(a, 0, 0.0) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            return phase < 0.5 ? 1.0 : -1.0;
        });
        register("trianglewave", a -> {
            double phase = arg(a, 0, 0.0) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            return 1.0 - 4.0 * Math.abs(Math.round(phase - 0.25) - (phase - 0.25));
        });
        register("sawtooth", a -> {
            double phase = arg(a, 0, 0.0) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            return 2.0 * phase - 1.0;
        });
        register("pulsewave", a -> {
            double phase = arg(a, 0, 0.0) % 1.0;
            if (phase < 0.0) {
                phase += 1.0;
            }
            double duty = clamp01(arg(a, 1, 0.5));
            return phase < duty ? 1.0 : -1.0;
        });
        register("bounce", a -> {
            double x = clamp01(arg(a, 0, 0.0));
            double n1 = 7.5625;
            double d1 = 2.75;
            if (x < 1.0 / d1) {
                return n1 * x * x;
            } else if (x < 2.0 / d1) {
                x -= 1.5 / d1;
                return n1 * x * x + 0.75;
            } else if (x < 2.5 / d1) {
                x -= 2.25 / d1;
                return n1 * x * x + 0.9375;
            } else {
                x -= 2.625 / d1;
                return n1 * x * x + 0.984375;
            }
        });
        register("elastic", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            if (t == 0.0 || t == 1.0) {
                return t;
            }
            double c4 = (2.0 * Math.PI) / 3.0;
            return Math.pow(2.0, -10.0 * t) * Math.sin((t * 10.0 - 0.75) * c4) + 1.0;
        });
        register("spring", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            double damping = arg(a, 1, 6.0);
            double freq = arg(a, 2, 12.0);
            return 1.0 - Math.exp(-damping * t) * Math.cos(freq * t);
        });
        register("bell", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            return Math.sin(t * Math.PI);
        });
        register("gaussian", a -> {
            double x = arg(a, 0, 0.0);
            double mu = arg(a, 1, 0.0);
            double sigma = Math.max(1e-6, arg(a, 2, 1.0));
            double d = (x - mu) / sigma;
            return Math.exp(-0.5 * d * d);
        });
        register("sigmoid", a -> 1.0 / (1.0 + Math.exp(-arg(a, 0, 0.0))));
        register("logit", a -> {
            double p = Math.max(1e-6, Math.min(1.0 - 1e-6, arg(a, 0, 0.5)));
            return Math.log(p / (1.0 - p));
        });
        register("bias", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            double b = Math.max(1e-6, Math.min(1.0 - 1e-6, arg(a, 1, 0.5)));
            return t / ((1.0 / b - 2.0) * (1.0 - t) + 1.0);
        });
        register("gain", a -> {
            double t = clamp01(arg(a, 0, 0.0));
            double g = Math.max(1e-6, Math.min(1.0 - 1e-6, arg(a, 1, 0.5)));
            if (t < 0.5) {
                return (t * 2.0) / ((1.0 / g - 2.0) * (1.0 - t * 2.0) + 1.0) * 0.5;
            }
            double u = t * 2.0 - 1.0;
            return (u / ((1.0 / (1.0 - g) - 2.0) * (1.0 - u) + 1.0)) * 0.5 + 0.5;
        });
        register("hash1d", a -> {
            double x = Math.sin(arg(a, 0, 0.0) * 12.9898) * 43758.5453;
            return x - Math.floor(x);
        });
        register("noise1d", a -> {
            double x = arg(a, 0, 0.0);
            double i = Math.floor(x);
            double f = x - i;
            double u = f * f * (3.0 - 2.0 * f);
            double h0 = Math.sin(i * 12.9898) * 43758.5453;
            h0 -= Math.floor(h0);
            double h1 = Math.sin((i + 1.0) * 12.9898) * 43758.5453;
            h1 -= Math.floor(h1);
            return h0 + (h1 - h0) * u;
        });
    }

    private static void registerInterpolationGeometryStats() {
        register("invlerp", a -> {
            double min = arg(a, 0, 0.0);
            double max = arg(a, 1, 1.0);
            double val = arg(a, 2, 0.0);
            return safeDiv(val - min, max - min);
        });
        register("remap", a -> {
            double val = arg(a, 0, 0.0);
            double inMin = arg(a, 1, 0.0);
            double inMax = arg(a, 2, 1.0);
            double outMin = arg(a, 3, 0.0);
            double outMax = arg(a, 4, 1.0);
            double t = safeDiv(val - inMin, inMax - inMin);
            return outMin + (outMax - outMin) * t;
        });
        register("hermite", a -> {
            double p0 = arg(a, 0, 0.0);
            double m0 = arg(a, 1, 0.0);
            double p1 = arg(a, 2, 1.0);
            double m1 = arg(a, 3, 0.0);
            double t = clamp01(arg(a, 4, 0.0));
            double t2 = t * t;
            double t3 = t2 * t;
            return (2.0 * t3 - 3.0 * t2 + 1.0) * p0
                    + (t3 - 2.0 * t2 + t) * m0
                    + (-2.0 * t3 + 3.0 * t2) * p1
                    + (t3 - t2) * m1;
        });
        register("bezier2", a -> {
            double p0 = arg(a, 0, 0.0);
            double p1 = arg(a, 1, 0.5);
            double p2 = arg(a, 2, 1.0);
            double t = clamp01(arg(a, 3, 0.0));
            double u = 1.0 - t;
            return u * u * p0 + 2.0 * u * t * p1 + t * t * p2;
        });
        register("bezier3", a -> {
            double p0 = arg(a, 0, 0.0);
            double p1 = arg(a, 1, 0.33);
            double p2 = arg(a, 2, 0.66);
            double p3 = arg(a, 3, 1.0);
            double t = clamp01(arg(a, 4, 0.0));
            double u = 1.0 - t;
            return u * u * u * p0 + 3.0 * u * u * t * p1 + 3.0 * u * t * t * p2 + t * t * t * p3;
        });
        register("catmullrom", a -> {
            double p0 = arg(a, 0, 0.0);
            double p1 = arg(a, 1, 0.0);
            double p2 = arg(a, 2, 1.0);
            double p3 = arg(a, 3, 1.0);
            double t = clamp01(arg(a, 4, 0.0));
            double t2 = t * t;
            double t3 = t2 * t;
            return 0.5 * ((2.0 * p1)
                    + (-p0 + p2) * t
                    + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * t2
                    + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * t3);
        });
        register("dist2d", a -> Math.hypot(arg(a, 2, 0.0) - arg(a, 0, 0.0), arg(a, 3, 0.0) - arg(a, 1, 0.0)));
        register("dist3d", a -> {
            double dx = arg(a, 3, 0.0) - arg(a, 0, 0.0);
            double dy = arg(a, 4, 0.0) - arg(a, 1, 0.0);
            double dz = arg(a, 5, 0.0) - arg(a, 2, 0.0);
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        });
        register("length2d", a -> Math.hypot(arg(a, 0, 0.0), arg(a, 1, 0.0)));
        register("length3d", a -> {
            double x = arg(a, 0, 0.0);
            double y = arg(a, 1, 0.0);
            double z = arg(a, 2, 0.0);
            return Math.sqrt(x * x + y * y + z * z);
        });
        register("dot2d", a -> arg(a, 0, 0.0) * arg(a, 2, 0.0) + arg(a, 1, 0.0) * arg(a, 3, 0.0));
        register("dot3d", a -> arg(a, 0, 0.0) * arg(a, 3, 0.0) + arg(a, 1, 0.0) * arg(a, 4, 0.0) + arg(a, 2, 0.0) * arg(a, 5, 0.0));
        register("cross2d", a -> arg(a, 0, 0.0) * arg(a, 3, 0.0) - arg(a, 1, 0.0) * arg(a, 2, 0.0));
        register("angle2d", a -> Math.atan2(arg(a, 1, 0.0), arg(a, 0, 0.0)));
        register("sum", a -> {
            double total = 0.0;
            for (double v : a) {
                total += v;
            }
            return total;
        });
        ScriptFunction avgFn = a -> {
            if (a.length == 0) {
                return 0.0;
            }
            double total = 0.0;
            for (double v : a) {
                total += v;
            }
            return total / a.length;
        };
        register("avg", avgFn);
        register("mean", avgFn);
        register("median", a -> {
            if (a.length == 0) {
                return 0.0;
            }
            double[] copy = Arrays.copyOf(a, a.length);
            Arrays.sort(copy);
            int mid = copy.length / 2;
            return copy.length % 2 == 0 ? (copy[mid - 1] + copy[mid]) * 0.5 : copy[mid];
        });
        register("variance", a -> {
            if (a.length == 0) {
                return 0.0;
            }
            double mean = avgFn.apply(a);
            double sumSq = 0.0;
            for (double v : a) {
                double d = v - mean;
                sumSq += d * d;
            }
            return sumSq / a.length;
        });
        register("stddev", a -> Math.sqrt(get("variance").apply(a)));
        register("product", a -> {
            if (a.length == 0) {
                return 0.0;
            }
            double prod = 1.0;
            for (double v : a) {
                prod *= v;
            }
            return prod;
        });
        register("choose", a -> {
            if (a.length <= 1) {
                return 0.0;
            }
            int idx = (int) Math.floor(arg(a, 0, 0.0));
            int clamped = Math.max(0, Math.min(a.length - 2, idx));
            return a[clamped + 1];
        });
    }
}
