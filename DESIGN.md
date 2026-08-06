---
name: MobiWave Sales OS
description: Field command center for phone distribution sales teams
---

# Design System: MobiWave Sales OS

## Overview

**Creative North Star: "The Field Command Center"**

This is a design system built for field teams who need clarity and speed. Every interaction is optimized for one-handed mobile use in varying conditions — bright sunlight, cramped spaces, and intermittent connectivity. The aesthetic is professional without being sterile: deep navy teal anchors trust and authority, while white space keeps information scannable under pressure.

The system prioritizes information hierarchy over decoration. Cards, stats, and action buttons are the primary visual vocabulary. Typography is bold and direct, spacing is compact but never cramped, and color is used strategically to guide attention to what matters most: sales numbers, commission status, and lead progress.

**Key Characteristics:**
- Mobile-first compact density with generous touch targets
- Deep navy teal and white palette with strategic accent colors
- Direct, scannable information hierarchy
- Professional authority without visual clutter
- Optimized for one-handed operation in the field

## Colors

The palette centers on deep navy teal for authority, crisp white for clarity, and warm accents for action states.

### Primary
- **Deep Navy Teal** (#0D3B4E): Primary actions, navigation active states, key data emphasis. Conveys trust and professionalism in sales context.

### Secondary
- **Warm Amber** (#F59E0B): Commission highlights, success states, achievement badges. Draws attention to positive financial indicators.

### Tertiary
- **Coral Alert** (#EF4444): Critical alerts, urgent actions, error states. Reserved for items requiring immediate field attention.

### Neutral
- **Clean White** (#FFFFFF): Primary background, card surfaces, content areas. Maximizes readability in bright outdoor conditions.
- **Slate Gray** (#64748B): Secondary text, labels, supporting information. Provides hierarchy without competing with primary content.
- **Light Border** (#E2E8F0): Subtle separators, card borders, divider lines. Defines structure without visual noise.

## Typography

**Display Font:** Inter (with system fallbacks)
**Body Font:** Inter (with system fallbacks)

**Character:** Clean, highly legible, and purpose-built for data-dense interfaces. Inter's generous x-height and open counters ensure readability on small screens in bright light.

### Hierarchy
- **Display** (700, clamp(1.5rem, 4vw, 2rem), 1.2): Hero metrics, commission totals, primary stats. Bold and immediate.
- **Headline** (600, 1.25rem, 1.3): Section headers, screen titles. Clear navigation anchors.
- **Title** (600, 1rem, 1.4): Card titles, list item primary text. Scannable content markers.
- **Body** (400, 0.875rem, 1.5): Descriptions, supporting text, field notes. Compact but readable.
- **Label** (500, 0.75rem, 0.05em, UPPERCASE): Status badges, category tags, metadata. Quick visual scanning.

## Layout

Mobile-first single-column layout with compact spacing rhythm. Cards stack vertically with 8px gaps. Touch targets minimum 44px. Content areas use 16px horizontal padding for thumb reach. Navigation bar fixed at bottom with 5 destinations. Stats and metrics use 2-column grid on dashboard, stacking to single column on narrow screens.

## Elevation & Depth

Flat design with subtle tonal layering. Depth conveyed through background color shifts rather than shadows. Cards use white surface on light gray background to create visual separation. Primary actions use color contrast rather than elevation to draw attention.

## Shapes

Minimal corner radius strategy. Cards use 8px radius for approachable containment. Buttons use pill shape (full radius) for touch-friendly interaction. Inputs use 4px radius for clean definition. No decorative clipping or complex geometry — functional shapes that serve mobile interaction.

## Components

### Buttons
- **Shape:** Pill (full radius)
- **Primary:** Deep navy teal background, white text, 12px 24px padding. Compact but touchable.
- **Hover / Focus:** Subtle opacity shift, focus ring in accent color
- **Secondary / Ghost:** Transparent background, teal border or text, used for less prominent actions

### Cards
- **Corner Style:** 8px radius
- **Background:** White surface on light gray container
- **Shadow Strategy:** None — tonal layering only
- **Border:** 1px light border for definition
- **Internal Padding:** 16px

### Inputs / Fields
- **Style:** Light gray background, subtle border, clean typography
- **Focus:** Border shifts to primary teal, subtle glow
- **Error:** Coral border with clear error message
- **Disabled:** Reduced opacity, clear visual state

### Navigation
- **Style:** Bottom navigation bar, 5 destinations
- **Typography:** Label case, compact spacing
- **Default:** Gray icon and label
- **Active:** Primary teal icon and label, bold weight
- **Mobile treatment:** Fixed bottom, safe area aware

### Stat Cards
- **Style:** Compact card with large metric, small label
- **Background:** White surface
- **Typography:** Display weight for metric, label case for descriptor
- **Accent:** Optional color indicator for positive/negative values

### List Items
- **Style:** Clean horizontal layout, leading icon/avatar, trailing action
- **Padding:** 12px vertical for touch targets
- **Divider:** Subtle border-bottom, no heavy lines
- **State:** Touch feedback with subtle background shift

## Do's and Don'ts

### Do:
- **Do** use white backgrounds for outdoor readability in bright conditions
- **Do** maintain minimum 44px touch targets for field use
- **Do** use navy teal for primary actions and active states
- **Do** keep information density compact but never cramped
- **Do** use amber for commission and achievement highlights
- **Do** use coral sparingly for urgent alerts only

### Don't:
- **Don't** use shadows for depth — rely on tonal layering
- **Don't** clutter screens with decorative elements
- **Don't** use small touch targets below 44px
- **Don't** mix too many accent colors — keep hierarchy clear
- **Don't** use light gray text on white backgrounds
- **Don't** create visual noise that competes with data
