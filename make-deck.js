"use strict";
const pptxgen = require("pptxgenjs");

const OUT = "/home/mordorman/Documents/Repo/Eureka/eureka-presentation.pptx";

// ── palette ──────────────────────────────────────────────────────────────
const C = {
  bg:        "090B10",
  bg2:       "0E1420",
  bg3:       "141C2E",
  blue:      "3B82F6",
  blueDk:    "1D4ED8",
  blueLt:    "93C5FD",
  green:     "22C55E",
  greenDk:   "15803D",
  greenLt:   "86EFAC",
  orange:    "FB923C",
  purple:    "A855F7",
  purpleDk:  "4C1D95",
  purpleLt:  "D8B4FE",
  grey:      "94A3B8",
  greyLt:    "CBD5E1",
  white:     "F8FAFC",
  dim:       "475569",
};

const pres = new pptxgen();
pres.layout  = "LAYOUT_16x9";
pres.author  = "Eureka";
pres.title   = "Eureka — System Design & Implementation";

const W = 10, H = 5.625;

function bgFill(slide, color = C.bg) {
  slide.background = { color };
}

function rule(slide, y, color = C.dim, w = 0.5) {
  slide.addShape(pres.shapes.LINE, {
    x: 0.45, y, w: W - 0.9, h: 0,
    line: { color, width: w },
  });
}

function slideNum(slide, n) {
  slide.addText(`${n} / 10`, {
    x: W - 1.1, y: H - 0.32, w: 0.9, h: 0.22,
    fontSize: 8, color: C.dim, align: "right", margin: 0,
  });
}

// section label chip — placed ABOVE the title (y: 0.08)
function chip(slide, label, bgColor = C.blueDk) {
  const tw = label.length * 0.093 + 0.28;
  slide.addShape(pres.shapes.RECTANGLE, {
    x: 0.45, y: 0.08, w: tw, h: 0.24,
    fill: { color: bgColor },
    line: { color: bgColor },
  });
  slide.addText(label, {
    x: 0.45, y: 0.08, w: tw, h: 0.24,
    fontSize: 7.5, bold: true, color: C.white,
    align: "center", valign: "middle", margin: 0,
  });
}

// accent left bar + card background
function card(slide, x, y, w, h, accentColor = C.blue) {
  slide.addShape(pres.shapes.RECTANGLE, {
    x, y, w, h,
    fill: { color: C.bg3 },
    line: { color: C.dim, width: 0.3 },
  });
  slide.addShape(pres.shapes.RECTANGLE, {
    x, y, w: 0.05, h,
    fill: { color: accentColor },
    line: { color: accentColor },
  });
}

// title + optional subtitle; chip already placed above
function header(slide, title, subtitle = null) {
  slide.addText(title, {
    x: 0.45, y: 0.36, w: W - 0.9, h: 0.52,
    fontSize: 26, bold: true, color: C.white,
    fontFace: "Calibri", margin: 0,
  });
  if (subtitle) {
    slide.addText(subtitle, {
      x: 0.45, y: 0.88, w: W - 0.9, h: 0.26,
      fontSize: 11, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  }
  rule(slide, subtitle ? 1.18 : 0.96);
}

// monospace helper — Courier New renders cleanly in LibreOffice
function mono(text) { return text; }
const MONO = "Courier New";

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 1 — TITLE
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl, C.bg);

  // Left dark panel
  sl.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 4.3, h: H,
    fill: { color: C.bg2 },
    line: { color: C.bg2 },
  });
  sl.addShape(pres.shapes.LINE, {
    x: 4.3, y: 0.3, w: 0, h: H - 0.6,
    line: { color: C.blue, width: 1.5 },
  });

  // Left panel — branding
  sl.addText("EUREKA", {
    x: 0.5, y: 1.35, w: 3.6, h: 1.0,
    fontSize: 56, bold: true, color: C.white,
    fontFace: "Calibri", charSpacing: 6, margin: 0,
  });
  sl.addText("Array Analysis Utility", {
    x: 0.5, y: 2.42, w: 3.6, h: 0.36,
    fontSize: 14, color: C.grey, fontFace: "Calibri", margin: 0,
  });
  sl.addText("System Design & Implementation", {
    x: 0.5, y: 2.78, w: 3.6, h: 0.30,
    fontSize: 11, color: C.dim, fontFace: "Calibri", italic: true, margin: 0,
  });

  // Tag pills — two rows so nothing clips at column boundary
  const tagRows = [
    [["Spring Boot 4", C.blueDk], ["Java 25 LTS", C.greenDk]],
    [["Multithreaded",  "4C1D95"], ["Docker",     "0F4C81"]],
  ];
  tagRows.forEach((row, ri) => {
    let tx = 0.5;
    const ty = 3.30 + ri * 0.38;
    row.forEach(([lbl, bg]) => {
      const tw = lbl.length * 0.093 + 0.26;
      sl.addShape(pres.shapes.RECTANGLE, {
        x: tx, y: ty, w: tw, h: 0.28,
        fill: { color: bg }, line: { color: bg },
      });
      sl.addText(lbl, {
        x: tx, y: ty, w: tw, h: 0.28,
        fontSize: 8, color: C.white, bold: true,
        align: "center", valign: "middle", margin: 0,
      });
      tx += tw + 0.1;
    });
  });

  // Separator line in left panel
  rule(sl, 3.86, C.dim, 0.3);

  sl.addText("5-Minute Technical Overview", {
    x: 0.5, y: 3.94, w: 3.6, h: 0.26,
    fontSize: 9, color: C.dim, fontFace: "Calibri", italic: true, margin: 0,
  });

  // Right panel — three pipeline steps
  const steps = [
    { num: "01", label: "GENERATE",  desc: "N random arrays with unique values from [min, max]",   col: C.blue   },
    { num: "02", label: "ANALYSE",   desc: "Find integers missing from every array",                col: C.purple },
    { num: "03", label: "EXTRACT",   desc: "Largest prime from available set · or No primes found", col: C.green  },
  ];
  steps.forEach((s, i) => {
    const ry = 1.1 + i * 1.38;
    sl.addShape(pres.shapes.RECTANGLE, {
      x: 4.55, y: ry, w: 5.1, h: 1.12,
      fill: { color: C.bg3 }, line: { color: C.dim, width: 0.3 },
    });
    sl.addShape(pres.shapes.RECTANGLE, {
      x: 4.55, y: ry, w: 0.05, h: 1.12,
      fill: { color: s.col }, line: { color: s.col },
    });
    sl.addText(s.num, {
      x: 4.72, y: ry + 0.12, w: 0.5, h: 0.32,
      fontSize: 11, bold: true, color: s.col, fontFace: MONO, margin: 0,
    });
    sl.addText(s.label, {
      x: 5.26, y: ry + 0.10, w: 4.2, h: 0.36,
      fontSize: 15, bold: true, color: C.white, fontFace: "Calibri", margin: 0,
    });
    sl.addText(s.desc, {
      x: 5.26, y: ry + 0.52, w: 4.2, h: 0.46,
      fontSize: 10.5, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  slideNum(sl, 1);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 2 — SYSTEM OVERVIEW
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl);
  chip(sl, "OVERVIEW", C.blueDk);
  header(sl, "System Overview", "What does Eureka do?");

  // Three pipeline cards
  const cols = [
    { x: 0.45, label: "01  GENERATE",   col: C.blue,
      lines: ["N random integer arrays", "Unique values via shuffle", "Range: [min, max]"] },
    { x: 3.58, label: "02  ANALYSE",    col: C.purple,
      lines: ["Scan every integer in [min, max]", "Find those missing from all arrays", "Returns sorted list"] },
    { x: 6.72, label: "03  EXTRACT",    col: C.green,
      lines: ["Largest prime in available set", "Optional<Integer> result", '"No primes found." fallback'] },
  ];
  cols.forEach(({ x, label, col, lines }) => {
    card(sl, x, 1.30, 2.95, 1.76, col);
    sl.addText(label, {
      x: x + 0.14, y: 1.40, w: 2.7, h: 0.30,
      fontSize: 11, bold: true, color: col, fontFace: "Calibri", margin: 0,
    });
    lines.forEach((ln, i) => {
      sl.addText(ln, {
        x: x + 0.14, y: 1.80 + i * 0.32, w: 2.72, h: 0.28,
        fontSize: 10.5, color: C.greyLt, fontFace: "Calibri", margin: 0,
      });
    });
  });

  // Config section
  sl.addText("All behaviour driven by external configuration", {
    x: 0.45, y: 3.22, w: W - 0.9, h: 0.30,
    fontSize: 12, bold: true, color: C.white, margin: 0,
  });

  const props = [
    ["eureka.array.count",   "Number of arrays to generate"],
    ["eureka.array.size",    "Unique integers per array"],
    ["eureka.array.min/max", "Inclusive integer range"],
    ["eureka.array.threads", "Worker threads for extraction"],
  ];
  // 2x2 grid layout — rows spread to fill slide
  props.forEach(([prop, desc], i) => {
    const px = i < 2 ? 0.45 : 5.3;
    const py = 3.72 + (i % 2) * 0.60;
    sl.addText(prop, {
      x: px, y: py, w: 2.45, h: 0.30,
      fontSize: 9.5, color: C.orange, fontFace: MONO, margin: 0,
    });
    sl.addText(desc, {
      x: px + 2.55, y: py, w: 2.2, h: 0.30,
      fontSize: 9.5, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  sl.addText("Delivered as a Docker container — all config via environment variables", {
    x: 0.45, y: H - 0.40, w: W - 0.9, h: 0.26,
    fontSize: 9.5, color: C.dim, italic: true, margin: 0,
  });
  slideNum(sl, 2);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 3 — ARCHITECTURE
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl);
  chip(sl, "ARCHITECTURE", C.blueDk);
  header(sl, "Service Structure", "Constructor injection throughout — fully testable without Spring context");

  // Left spine — 4 boxes, spread to fill column
  const spine = [
    { label: "ENV / application.properties", sub: "source of truth",                col: C.orange, y: 1.28 },
    { label: "ArrayConfig",                   sub: "@ConfigurationProperties",        col: C.orange, y: 2.10 },
    { label: "EurekaApplication",             sub: "@SpringBootApplication",          col: C.blue,   y: 2.92 },
    { label: "CliRunner",                     sub: "CommandLineRunner · @Component",  col: C.blue,   y: 3.74 },
  ];
  spine.forEach(({ label, sub, col, y }) => {
    card(sl, 0.45, y, 3.8, 0.62, col);
    sl.addText(label, {
      x: 0.62, y: y + 0.08, w: 3.5, h: 0.26,
      fontSize: 11, bold: true, color: col, fontFace: "Calibri", margin: 0,
    });
    sl.addText(sub, {
      x: 0.62, y: y + 0.34, w: 3.5, h: 0.22,
      fontSize: 9, color: C.grey, fontFace: MONO, margin: 0,
    });
  });

  // Vertical connector along left side of spine
  sl.addShape(pres.shapes.LINE, {
    x: 0.22, y: 1.28, w: 0, h: 3.08,
    line: { color: C.dim, width: 0.6 },
  });

  // Three service cards (right column, spread to fill)
  const svcs = [
    { label: "ArrayGeneratorService",  desc: "Generates N arrays · unique values via shuffle",   col: C.blue,   x: 4.65, y: 1.28 },
    { label: "AvailableNumberService", desc: "Finds missing integers · multithreaded workers",    col: C.purple, x: 4.65, y: 2.60 },
    { label: "PrimeAnalysisService",   desc: "Largest prime · Optional<Integer> return type",     col: C.green,  x: 4.65, y: 3.92 },
  ];
  svcs.forEach(({ label, desc, col, x, y }) => {
    card(sl, x, y, 5.0, 0.88, col);
    sl.addText(label, {
      x: x + 0.14, y: y + 0.10, w: 4.7, h: 0.28,
      fontSize: 11, bold: true, color: col, fontFace: "Calibri", margin: 0,
    });
    sl.addText(desc, {
      x: x + 0.14, y: y + 0.44, w: 4.7, h: 0.36,
      fontSize: 9.5, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  // GeneratedArray — full-width footer card
  card(sl, 0.45, H - 0.62, W - 0.9, 0.44, C.green);
  sl.addText("GeneratedArray  (record · immutable)  ·  id : int  ·  values : List<Integer>  ·  flows: Generator → CliRunner → AvailableNumberService", {
    x: 0.62, y: H - 0.55, w: W - 1.1, h: 0.26,
    fontSize: 9, color: C.greenLt, fontFace: "Calibri", margin: 0,
  });

  slideNum(sl, 3);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 4 — DESIGN DECISION 1: UNIQUENESS
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl);
  chip(sl, "DESIGN DECISION  01", C.blueDk);
  header(sl, "Intra-Array Uniqueness", "No deduplication needed — guaranteed by construction");

  // Naive vs chosen — side by side
  card(sl, 0.45, 1.28, 4.2, 1.18, "EF4444");
  sl.addText("Naive Approach", {
    x: 0.62, y: 1.36, w: 3.9, h: 0.28,
    fontSize: 12, bold: true, color: "EF4444", fontFace: "Calibri", margin: 0,
  });
  sl.addText("Generate randoms · check Set for duplicates\nO(n²) worst case · requires retries · non-deterministic", {
    x: 0.62, y: 1.68, w: 3.9, h: 0.68,
    fontSize: 10, color: C.grey, fontFace: "Calibri", margin: 0,
  });

  card(sl, 5.0, 1.28, 4.6, 1.18, C.green);
  sl.addText("Chosen Approach", {
    x: 5.16, y: 1.36, w: 4.3, h: 0.28,
    fontSize: 12, bold: true, color: C.green, fontFace: "Calibri", margin: 0,
  });
  sl.addText("Build full range list · shuffle · subList(0, size)\nO(range) · zero collisions · clean · deterministic", {
    x: 5.16, y: 1.68, w: 4.3, h: 0.68,
    fontSize: 10, color: C.grey, fontFace: "Calibri", margin: 0,
  });

  // Three-step code flow
  const steps2 = [
    { n: "1", code: "IntStream.rangeClosed(min, max)",  desc: "Every integer exactly once",  col: C.blue   },
    { n: "2", code: "Collections.shuffle(pool)",        desc: "Randomise order in O(range)", col: C.purple },
    { n: "3", code: "pool.subList(0, size)",            desc: "Take first N — done",         col: C.green  },
  ];
  steps2.forEach(({ n, code, desc, col }, i) => {
    const sx = 0.45 + i * 3.18;
    card(sl, sx, 2.62, 2.96, 1.02, col);
    sl.addText(n, {
      x: sx + 0.14, y: 2.70, w: 0.3, h: 0.30,
      fontSize: 15, bold: true, color: col, fontFace: MONO, margin: 0,
    });
    sl.addText(code, {
      x: sx + 0.48, y: 2.72, w: 2.36, h: 0.28,
      fontSize: 8.5, color: C.white, fontFace: MONO, margin: 0,
    });
    sl.addText(desc, {
      x: sx + 0.48, y: 3.10, w: 2.36, h: 0.44,
      fontSize: 9.5, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  // Trade-off notes — spread below step cards
  sl.addText("Trade-off:  Memory is O(range), not O(size). Acceptable for configured ranges.", {
    x: 0.45, y: 3.80, w: W - 0.9, h: 0.28,
    fontSize: 10, color: C.dim, italic: true, fontFace: "Calibri", margin: 0,
  });
  sl.addText("For very large ranges a partial Fisher-Yates shuffle would be preferred.", {
    x: 0.45, y: 4.10, w: W - 0.9, h: 0.28,
    fontSize: 10, color: C.dim, italic: true, fontFace: "Calibri", margin: 0,
  });

  // Result callout
  card(sl, 0.45, 4.46, W - 0.9, 0.52, C.green);
  sl.addText("Result:  Zero collision probability · no retry logic · deterministic runtime · clean code", {
    x: 0.62, y: 4.54, w: W - 1.1, h: 0.28,
    fontSize: 10.5, color: C.greenLt, fontFace: "Calibri", bold: true, margin: 0,
  });

  slideNum(sl, 4);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 5 — DESIGN DECISION 2: MULTITHREADING
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl);
  chip(sl, "DESIGN DECISION  02", C.purpleDk);
  header(sl, "Parallel Available-Number Extraction", "Thread safety via immutability — not locks");

  // Why + key insight — full width
  card(sl, 0.45, 1.28, 9.1, 0.78, C.purple);
  sl.addText("Why multithread?", {
    x: 0.62, y: 1.34, w: 4.5, h: 0.26,
    fontSize: 11, bold: true, color: C.purpleLt, fontFace: "Calibri", margin: 0,
  });
  sl.addText("For large ranges (e.g. 0–1,000,000) scanning every integer is CPU-bound. Partitioning the range across threads makes it scale linearly with core count.", {
    x: 0.62, y: 1.60, w: 4.4, h: 0.36,
    fontSize: 9.5, color: C.grey, fontFace: "Calibri", margin: 0,
  });
  sl.addText("Key insight:", {
    x: 5.3, y: 1.34, w: 1.0, h: 0.26,
    fontSize: 10, bold: true, color: C.purple, fontFace: "Calibri", margin: 0,
  });
  sl.addText("usedValues Set built once · read-only · safely shared with zero synchronisation", {
    x: 6.32, y: 1.34, w: 3.0, h: 0.26,
    fontSize: 9.5, color: C.greyLt, fontFace: "Calibri", margin: 0,
  });
  sl.addText("No locks · no ConcurrentHashMap · no volatile · pure immutability", {
    x: 5.3, y: 1.60, w: 4.0, h: 0.38,
    fontSize: 9.5, color: C.grey, fontFace: "Calibri", italic: true, margin: 0,
  });

  // 6-step flow — 2 columns × 3 rows, spread to fill slide
  const flow = [
    { n: "1", t: "buildUsedValuesSet(arrays)",      d: "read-only Set<Integer>, shared",    col: C.blue   },
    { n: "2", t: "partitionRange(threads)",          d: "ceil(rangeSize / N) per chunk",     col: C.purple },
    { n: "3", t: "executor.submit(Callable)",        d: "one task per partition",             col: C.purple },
    { n: "4", t: "scanPartition(pMin, pMax, set)",   d: "no shared mutable state",           col: C.purple },
    { n: "5", t: "future.get() for each in order",  d: "merged result already sorted",       col: C.blue   },
    { n: "6", t: "executor.shutdown()",              d: "in finally block — no thread leak",  col: C.grey   },
  ];
  flow.forEach(({ n, t, d, col }, i) => {
    const cx = i < 3 ? 0.45 : 5.25;
    const ry = 2.22 + (i % 3) * 0.94;
    card(sl, cx, ry, 4.5, 0.80, col);
    sl.addText(n, {
      x: cx + 0.14, y: ry + 0.12, w: 0.28, h: 0.28,
      fontSize: 11, bold: true, color: col, fontFace: MONO, margin: 0,
    });
    sl.addText(t, {
      x: cx + 0.46, y: ry + 0.10, w: 3.9, h: 0.28,
      fontSize: 9.5, color: C.white, fontFace: MONO, margin: 0,
    });
    sl.addText(d, {
      x: cx + 0.46, y: ry + 0.44, w: 3.9, h: 0.26,
      fontSize: 9, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  slideNum(sl, 5);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 6 — DESIGN DECISION 3: OPTIONAL
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl);
  chip(sl, "DESIGN DECISION  03", C.greenDk);
  header(sl, "Expressing Absence Without Null", "The return type communicates the contract");

  sl.addText("Problem:  There may be no prime in the available numbers. How do we signal this?", {
    x: 0.45, y: 1.26, w: W - 0.9, h: 0.28,
    fontSize: 11, color: C.greyLt, fontFace: "Calibri", margin: 0,
  });

  // Options comparison — 4 rows, spread to fill slide
  const opts = [
    { label: "return -1",                verdict: "fragile — meaningless sentinel value to caller",   col: "EF4444", bg: "1A0808", ok: false },
    { label: "return null",              verdict: "NullPointerException risk — forces null checks",   col: "EF4444", bg: "1A0808", ok: false },
    { label: "throw Exception",          verdict: "wrong — absence of a prime is not an error",       col: "F59E0B", bg: "1A1208", ok: false },
    { label: "return Optional<Integer>", verdict: "intent in the type system · compiler enforces it", col: C.green,  bg: "081A0E", ok: true  },
  ];
  // Option rows: step 0.68, height 0.56. Row 3 ends at 1.60 + 3×0.68 + 0.56 = 4.20
  opts.forEach(({ label, verdict, col, bg, ok }, i) => {
    const oy = 1.60 + i * 0.68;
    sl.addShape(pres.shapes.RECTANGLE, {
      x: 0.45, y: oy, w: 9.1, h: 0.56,
      fill: { color: bg }, line: { color: col, width: ok ? 1.2 : 0.3 },
    });
    sl.addText((ok ? "✓" : "✗") + "  " + label, {
      x: 0.62, y: oy + 0.13, w: 3.4, h: 0.28,
      fontSize: 11, color: ok ? C.green : "EF4444", fontFace: MONO, margin: 0,
    });
    sl.addText(verdict, {
      x: 4.12, y: oy + 0.13, w: 5.3, h: 0.28,
      fontSize: 11, color: col, fontFace: "Calibri", bold: ok, margin: 0,
    });
  });

  // Usage example — below row 3 (ends at 4.20)
  rule(sl, 4.30, C.dim, 0.3);
  sl.addText("Usage in CliRunner:", {
    x: 0.45, y: 4.36, w: 2.1, h: 0.26,
    fontSize: 10, color: C.grey, fontFace: "Calibri", margin: 0,
  });
  sl.addText('findLargestPrime(available).ifPresentOrElse(p -> print("Largest prime: " + p),  () -> print("No primes found."))', {
    x: 2.58, y: 4.36, w: 7.0, h: 0.28,
    fontSize: 9, color: C.greenLt, fontFace: MONO, margin: 0,
  });

  // Takeaway callout
  card(sl, 0.45, 4.72, W - 0.9, 0.50, C.green);
  sl.addText("The type system is the documentation — no null checks, no sentinel values, no if/else, no exceptions", {
    x: 0.62, y: 4.80, w: W - 1.1, h: 0.28,
    fontSize: 10.5, color: C.greenLt, fontFace: "Calibri", bold: true, margin: 0,
  });

  slideNum(sl, 6);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 7 — EDGE CASES
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl);
  chip(sl, "EDGE CASES", C.orange);
  header(sl, "What Could Go Wrong?", "Every failure mode is handled before it reaches the user");

  const cases = [
    { trigger: "size > (max - min + 1)",      handler: "ArrayConfig.validate() throws IllegalStateException on startup",   col: "F59E0B" },
    { trigger: "max <= min",                   handler: "validate() throws — 'max must be greater than min'",               col: "F59E0B" },
    { trigger: "threads > rangeSize",          handler: "Math.min(threads, rangeSize) — no empty partition, no IOOBE",     col: C.purple },
    { trigger: "all range values are used",    handler: "findAvailable() returns []; findLargestPrime([]) returns empty",   col: C.blue   },
    { trigger: "single-element range [5, 5]",  handler: "1 partition, 1 thread, returns [5] if unused",                    col: C.blue   },
    { trigger: "count = 0  or  size = 0",      handler: "setCount / setSize validators throw IllegalArgumentException",    col: "EF4444" },
    { trigger: "worker thread interrupted",    handler: "interrupt() restored, RuntimeException rethrown with context",    col: C.grey   },
  ];
  cases.forEach(({ trigger, handler, col }, i) => {
    const ry = 1.26 + i * 0.52;
    card(sl, 0.45, ry, 9.1, 0.44, col);
    sl.addText(trigger, {
      x: 0.62, y: ry + 0.09, w: 3.2, h: 0.26,
      fontSize: 9.5, color: C.white, fontFace: MONO, bold: true, margin: 0,
    });
    sl.addText("→", {
      x: 3.92, y: ry + 0.09, w: 0.28, h: 0.26,
      fontSize: 11, color: col, fontFace: "Calibri", margin: 0,
    });
    sl.addText(handler, {
      x: 4.26, y: ry + 0.09, w: 5.15, h: 0.26,
      fontSize: 9.5, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  slideNum(sl, 7);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 8 — TESTING
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl);
  chip(sl, "TESTING", C.greenDk);
  header(sl, "138 Tests · 93.3% Line Coverage", "JaCoCo enforces >= 80% at mvn verify");

  // Three stat boxes — equal sizing, equal font size
  const stats = [
    { n: "138",   label: "Total Tests",    sub: "0 failures",         col: C.green  },
    { n: "93.3%", label: "Line Coverage",  sub: "JaCoCo enforced",    col: C.blue   },
    { n: "4",     label: "Test Classes",   sub: "unit + integration",  col: C.purple },
  ];
  stats.forEach(({ n, label, sub, col }, i) => {
    const sx = 0.45 + i * 3.18;
    sl.addShape(pres.shapes.RECTANGLE, {
      x: sx, y: 1.28, w: 2.96, h: 0.96,
      fill: { color: C.bg3 }, line: { color: col, width: 0.8 },
    });
    sl.addText(n, {
      x: sx + 0.10, y: 1.30, w: 2.76, h: 0.54,
      fontSize: 32, bold: true, color: col, fontFace: "Calibri", align: "center", margin: 0,
    });
    sl.addText(label, {
      x: sx + 0.10, y: 1.84, w: 2.76, h: 0.22,
      fontSize: 9, bold: true, color: C.white, fontFace: "Calibri", align: "center", margin: 0,
    });
    sl.addText(sub, {
      x: sx + 0.10, y: 2.04, w: 2.76, h: 0.18,
      fontSize: 8, color: C.grey, fontFace: "Calibri", align: "center", margin: 0,
    });
  });

  // Four test suite rows
  const suites = [
    { name: "ArrayGeneratorServiceTest",   n: "41", tags: "@ValueSource  @CsvSource  @MethodSource",   col: C.blue   },
    { name: "AvailableNumberServiceTest",  n: "33", tags: "thread-count sweeps · race-condition test", col: C.purple },
    { name: "PrimeAnalysisServiceTest",    n: "56", tags: "16 primes · 15 composites · boundaries",    col: C.green  },
    { name: "CliRunnerIntegrationTest",    n:  "8", tags: "@SpringBootTest · stdout capture",           col: C.orange },
  ];
  suites.forEach(({ name, n, tags, col }, i) => {
    const ry = 2.36 + i * 0.70;
    card(sl, 0.45, ry, 9.1, 0.58, col);
    sl.addText(n, {
      x: 0.62, y: ry + 0.14, w: 0.46, h: 0.26,
      fontSize: 13, bold: true, color: col, fontFace: MONO, margin: 0,
    });
    sl.addText(name, {
      x: 1.12, y: ry + 0.14, w: 3.4, h: 0.26,
      fontSize: 10, color: C.white, fontFace: MONO, margin: 0,
    });
    sl.addText(tags, {
      x: 4.64, y: ry + 0.14, w: 4.8, h: 0.26,
      fontSize: 9.5, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  slideNum(sl, 8);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 9 — LESSONS LEARNED
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl);
  chip(sl, "LESSONS LEARNED", C.dim);
  header(sl, "From Design to Delivery", "Five takeaways from the implementation journey");

  const lessons = [
    { n: "01", title: "Immutability beats synchronisation",
      body: "Sharing usedValues as a read-only Set eliminated every locking primitive. No ConcurrentHashMap, no synchronized, no volatile.",
      col: C.purple },
    { n: "02", title: "The type system is documentation",
      body: "Optional<Integer> at the method signature tells the caller 'this might not exist'. The compiler enforces correct handling — no docs needed.",
      col: C.green },
    { n: "03", title: "Configuration belongs at the boundary",
      body: "One @ConfigurationProperties class means every service is pure logic. No service calls System.getenv(). One change point, validated at startup.",
      col: C.orange },
    { n: "04", title: "Test the contract, not the implementation",
      body: "Parameterized sweeps prove correctness across a matrix of inputs. Thread-count consistency (1 thread == 16 threads) proves safety without inspecting internals.",
      col: C.blue },
    { n: "05", title: "Docker enforces architectural discipline",
      body: "The JAR must be self-contained, all config from outside, non-root user removes filesystem assumptions. Constraints are a gift.",
      col: C.grey },
  ];

  // Layout: 5 cards in single column, spread to fill slide
  lessons.forEach(({ n, title, body, col }, i) => {
    const ry = 1.24 + i * 0.82;
    card(sl, 0.45, ry, 9.1, 0.70, col);
    sl.addText(`${n}  ${title}`, {
      x: 0.62, y: ry + 0.08, w: 8.8, h: 0.26,
      fontSize: 10.5, bold: true, color: col, fontFace: "Calibri", margin: 0,
    });
    sl.addText(body, {
      x: 0.62, y: ry + 0.36, w: 8.8, h: 0.28,
      fontSize: 9.5, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  slideNum(sl, 9);
}

// ══════════════════════════════════════════════════════════════════════════
// SLIDE 10 — SUMMARY
// ══════════════════════════════════════════════════════════════════════════
{
  const sl = pres.addSlide();
  bgFill(sl, C.bg2);

  // Left dark panel
  sl.addShape(pres.shapes.RECTANGLE, {
    x: 0, y: 0, w: 4.5, h: H,
    fill: { color: C.bg }, line: { color: C.bg },
  });
  sl.addShape(pres.shapes.LINE, {
    x: 4.5, y: 0.3, w: 0, h: H - 0.6,
    line: { color: C.blue, width: 1.5 },
  });

  // Left header
  sl.addText("DELIVERABLES", {
    x: 0.5, y: 0.38, w: 3.8, h: 0.34,
    fontSize: 11, bold: true, color: C.grey, charSpacing: 3, fontFace: "Calibri", margin: 0,
  });

  // Four user story cards, evenly spanning the left column
  const stories = [
    { n: "US1", t: "Array Generation",  d: "Unique values · configurable count/size/range", col: C.blue   },
    { n: "US2", t: "Available Numbers", d: "Missing integers · AvailableNumberService",      col: C.purple },
    { n: "US3", t: "Prime Analysis",    d: "Largest prime · Optional<Integer> · fallback",   col: C.green  },
    { n: "US4", t: "Multithreading",    d: "ExecutorService · partitioned · Future-based",   col: C.orange },
  ];
  stories.forEach(({ n, t, d, col }, i) => {
    const sy = 0.84 + i * 1.10;
    card(sl, 0.5, sy, 3.8, 0.94, col);
    sl.addText(`✓  ${n}  ${t}`, {
      x: 0.68, y: sy + 0.10, w: 3.5, h: 0.30,
      fontSize: 11, bold: true, color: col, fontFace: "Calibri", margin: 0,
    });
    sl.addText(d, {
      x: 0.68, y: sy + 0.46, w: 3.5, h: 0.38,
      fontSize: 9.5, color: C.grey, fontFace: "Calibri", margin: 0,
    });
  });

  // Right header
  sl.addText("METRICS", {
    x: 4.72, y: 0.38, w: 5.0, h: 0.34,
    fontSize: 11, bold: true, color: C.grey, charSpacing: 3, fontFace: "Calibri", margin: 0,
  });

  // 2x2 metric grid — rows spread to fill column
  const metrics = [
    { label: "138",           sub: "tests · 0 failures",              col: C.green  },
    { label: "93.3%",         sub: "line coverage (≥ 80% enforced)",  col: C.blue   },
    { label: "SB 4.1.0-RC1",  sub: "Spring Boot version",             col: C.orange },
    { label: "Java 25 LTS",   sub: "runtime",                         col: C.blue   },
  ];
  metrics.forEach(({ label, sub, col }, i) => {
    const mx = i % 2 === 0 ? 4.72 : 7.22;
    const my = 0.84 + Math.floor(i / 2) * 1.58;
    sl.addShape(pres.shapes.RECTANGLE, {
      x: mx, y: my, w: 2.3, h: 1.34,
      fill: { color: C.bg3 }, line: { color: col, width: 0.8 },
    });
    sl.addText(label, {
      x: mx + 0.12, y: my + 0.14, w: 2.06, h: 0.60,
      fontSize: label.length > 6 ? 18 : 26, bold: true, color: col,
      fontFace: "Calibri", align: "center", margin: 0,
    });
    sl.addText(sub, {
      x: mx + 0.12, y: my + 0.80, w: 2.06, h: 0.40,
      fontSize: 8, color: C.grey, fontFace: "Calibri", align: "center", margin: 0,
    });
  });

  // Repo line — below the 2x2 grid (grid ends at 0.84+1.58+1.34=3.76)
  rule(sl, 3.86, C.dim, 0.3);
  sl.addText("Repo contents:", {
    x: 4.72, y: 3.94, w: 1.5, h: 0.26,
    fontSize: 9, bold: true, color: C.grey, fontFace: "Calibri", margin: 0,
  });
  sl.addText("source  ·  tests  ·  Dockerfile  ·  docker-compose.yml  ·  .env  ·  README.md  ·  system-design.png", {
    x: 4.72, y: 4.22, w: 4.9, h: 0.28,
    fontSize: 8.5, color: C.greyLt, fontFace: "Calibri", margin: 0,
  });

  // Footer
  sl.addText("EUREKA", {
    x: 4.72, y: H - 0.40, w: 2.0, h: 0.28,
    fontSize: 11, bold: true, color: C.blue, charSpacing: 4, fontFace: "Calibri", margin: 0,
  });
  slideNum(sl, 10);
}

// ── write file ───────────────────────────────────────────────────────────
pres.writeFile({ fileName: OUT })
  .then(() => console.log("Saved:", OUT))
  .catch(e => { console.error(e); process.exit(1); });
