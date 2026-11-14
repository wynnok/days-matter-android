# Android design refresh — Apple-calibrated system

Date: 2026-11-14
Scope: the Android client only. The Cloudflare web client keeps its own design language and
the same product behaviour; nothing in this document is a functional change.

## Intent

A countdown app is read at a glance, many times a day. The refresh therefore optimises for
calm, fast scanning and a clear sense of place:

- one accent colour, used for actions and "days until" only;
- grouped inset lists instead of a card per item;
- a single large title per screen that collapses into a compact bar;
- motion that explains state changes, never decorates;
- every value from one token file (ui/Theme.kt).

## Tokens

All colour, type, radius and motion values live in
app/src/main/java/top/zwtx/daysmatter/ui/Theme.kt. Screens read AppTheme.colors, AppType and
AppMetric; no screen declares a literal colour.

### Colour

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| canvas | #F2F2F7 | #000000 | page background |
| surface | #FFFFFF | #1C1C1E | grouped cards, rows |
| fill | #EDEDF2 | #2C2C2E | fields, segmented track, quiet chips |
| label | #1D1D1F | #F5F5F7 | primary text |
| labelSecondary | #6B6B70 | #A1A1A6 | section labels, supporting text |
| labelTertiary | #9A9AA0 | #6E6E73 | metadata, chevrons |
| separator | #E3E3E8 | #2E2E31 | hairlines |
| accent | #0066D6 | #0A84FF | actions, countdown values, selection |
| danger | #D70015 | #FF453A | destructive actions |
| heroSurface | #16161A | #1A1A1C | featured countdown card |

The featured card stays ink in both modes. Its only colour is a soft radial wash built from
the event's category colour at 24–26% alpha, so the card reads as one material rather than a
gradient.

Secondary hues live in the same palette as a small ramp (tintOrange, tintGreen, tintBlue,
tintIndigo, tintPurple, tintTeal, tintGray) for settings glyphs and category fallbacks. No
screen declares a literal colour; the window background mirrors canvas through a comment-linked
resource.

### Type

System face, Apple optical sizes and tracking.

| Style | Size / line | Weight | Use |
| --- | --- | --- | --- |
| largeTitle | 34 / 40 | Bold | screen titles |
| title1 | 28 / 34 | Bold | featured event name (detail) |
| title2 | 22 / 28 | Bold | featured event name (home), dialogs |
| title3 | 20 / 25 | SemiBold | names in rows, numbers in stats |
| headline | 17 / 22 | SemiBold | row titles, buttons |
| body | 17 / 24 | Regular | primary reading |
| footnote | 13 / 18 | Regular | supporting text, section labels |
| caption | 12 / 16 | Regular | metadata, hints |
| numeralHero | 72 / 74 | SemiBold, tabular | the featured countdown |

Countdown numerals use tabular figures so digits do not shift while they animate.

### Metrics and motion

- gutter 20dp, grouped-card radius 20dp, hero radius 28dp, control radius 14dp, hairline 0.6dp;
- header: 52dp row + 24dp context line when expanded, 52dp collapsed, plus the status-bar
  inset; both grow with the font scale so titles and subtitles never clip;
- the header material is the canvas tone (not the card tone): it paints nothing at rest and
  switches to a canvas-coloured frosted sheet only once content slides under it, so neither
  mode shows a raised band above the page;
- motion: press spring (0.62 / 900), settle spring (0.84 / 340), page push 320ms fade + 1/6 slide.
  Only transform and alpha animate. Number changes cross-fade with a 6dp rise;
- Compose honours the system animator duration scale, so "remove animations" reduces every
  transition in the app without a separate code path.

## Structure

### Chrome

- Header (PageHeader): one 52dp row holding the back control, the 34sp title and the page
  actions, with a single line of context beneath it while expanded. Scrolling shrinks the
  header to that row alone and crossfades the title to 17sp in place; a hairline and a
  frosted backdrop appear only once content is behind it (Haze ultra-thin material).
- Tab bar: a floating capsule with 记录, a filled accent compose button, and 我的. It blurs
  the list beneath it and clears the navigation-bar inset.
- Bottom padding: every scroll container reserves tab-bar clearance so the last row is
  never trapped under the bar.

### Home

1. Category strip: horizontal pills with per-category counts, plus one fixed control that
   opens category management.
2. Featured countdown: the nearest upcoming event (or the most recent past one), shown at
   72sp with its date and repeat rule.
3. Summary band: event total, next-7-days count, pending count.
4. The events, as one grouped card of rows (or a two-column grid, toggled from the header).

### Category management (changed)

The old modal drawer mixed browsing, filtering, adding and editing in one 300dp sheet. The
new flow separates the jobs:

- filtering lives on the home screen as a visible strip, always one tap away;
- the strip's trailing control opens a full 分类 page;
- tapping a row opens the editor; the editor holds name, colour, icon and the destructive
  action (删除分类) at the bottom, guarded by the "event still uses it" rule.

This removes the drawer entirely, gives categories a real page with a large title, and puts
deletion behind a deliberate step instead of a row-level bin icon.

### Detail

Featured hero, then grouped cards for date rules, reminders and sub-events, then a single
destructive row. Editing moved to the header; the floating two-button bar was removed.

### Forms

Grouped cards with 13sp labels above filled fields, a sliding segmented control for binary
choices, rows with chevrons for pickers (date, time, category), and a full-width primary
action at the end of the scroll. Pickers open as sheets or native dialogs instead of
dropdown menus.

## Accessibility

- Text pairs are checked against WCAG AA at their size (label on canvas 14.6:1 light, 17.8:1 dark;
  secondary 4.9:1 / 6.5:1; tertiary 4.9:1 / 6.5:1).
- Touch targets: rows 56dp, nav icons 44dp, primary actions 52dp, chips 34dp visual within a
  42dp strip.
- Every icon-only control has a content description; grouped rows merge semantics so a row
  reads as one item.
- Greyscale-safe: category identity is carried by icon and name, not colour alone.
- State is exposed, not implied: tabs, segmented controls and category pills report selected
  state; switches report checked state; icon-only buttons carry a content description.
- Keyboard and D-pad focus draws a 2dp accent ring inside the pressed surface; touch feedback
  is a 4% label wash plus a 0.985 press scale, without ripples.
- The collapsing header removes the hidden large title from the semantics tree so TalkBack
  never announces the page title twice.
