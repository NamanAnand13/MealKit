# MealBox MVP Design System

## Status and interpretation

This document defines a proposed design system for the MealBox MVP. It is not a confirmed brand guideline and does not establish final product names, logos, marketing claims, or operational policies.

The visual decisions below are proposed starting points for implementation planning. Confirmed product behavior comes from `00_PRODUCT_OVERVIEW.md`, `01_REQUIREMENTS.md`, `02_ARCHITECTURE.md`, `03_DATABASE_SCHEMA.md`, and `04_API_CONTRACT.md`. Items marked **Proposed** require founder or product approval.

The intended implementation stack is React, TypeScript, Vite, and Tailwind CSS.

The MVP includes one-time COD ordering only. Online payment and subscription/wallet screens, states, and copy throughout this document are deferred beyond MVP and are retained as future-scope reference. Do not design or implement online payment UI for the MVP.

## 1. Design Philosophy

MealBox should feel:

- **Clear:** customers can understand product type, serving size, preparation option, price, availability, and next action.
- **Reliable:** order, payment, wallet, and subscription states are explicit and never ambiguous.
- **Warm and fresh:** the interface should feel appetising without relying on excessive decoration.
- **Premium but accessible:** restrained surfaces, strong typography, and generous whitespace should make the experience feel considered rather than expensive or exclusive.
- **Operationally practical:** administration is the working interface for fulfilment staff, so speed and data clarity take priority over marketing style.
- **Mobile-first for customers:** the primary journey must remain usable on a narrow phone screen.

### Core experience principles

1. Use the minimum information needed for the current decision.
2. Keep product options and totals visible and predictable.
3. Prefer server-confirmed values for prices, availability, balances, totals, and status.
4. Use explicit labels instead of icon-only actions for important operations.
5. Use the same status meaning everywhere: customer, admin, email or notification content, and API state.
6. Protect customers from duplicate or silently successful actions. Use loading, pending, retry, and error states.
7. Do not imply an operational outcome that has not been confirmed by the server.
8. Avoid decorative motion. If motion is used, keep it brief and respect reduced-motion preferences.

## 2. Brand Identity and Visual Direction

**Proposed visual direction:**

- Warm off-white canvas
- Deep green primary brand colour
- Earthy secondary and accent colours
- High-quality food photography
- Clear, compact Sans-serif typography
- Minimal, rounded UI with restrained shadows

This direction is a design proposal, not an approved brand identity. It does not confirm a logo, brand name mark, specific food styling, campaign tone, or final brand voice.

### Brand traits

| Trait | Intended expression |
|---|---|
| Fresh | Light surfaces, natural green, crisp product photography |
| Useful | Direct labels, visible prices, clear quantity controls |
| Trustworthy | Stable layout, explicit states, calm error handling |
| Familiar | Standard commerce patterns and conventional navigation |
| Modern | Simple cards, restrained radius, clean spacing |

### Voice and writing style

- Use short, direct sentences.
- State actions before descriptions: “Add to cart,” “Top up wallet,” “View order.”
- Use customer terms such as “1 person,” “2 people,” “4 people,” “Ready-to-cook,” and “Fully prepared.”
- Do not call a fully prepared kit ready-to-eat unless that interpretation is approved.
- Avoid vague success copy such as “Done” for payments or fulfilment.
- Include the affected object in confirmations: “Order placed,” “Subscription created,” “Wallet top-up pending.”

## 3. Colour Palette

**Status:** Proposed, pending brand approval.

### Proposed palette

| Role | Name | HEX | Primary use |
|---|---|---|---|
| Primary | Deep Green 700 | `#24543A` | Main actions, active navigation, links, strong brand moments |
| Primary Hover | Deep Green 800 | `#1B402D` | Pressed and hover primary states |
| Primary Surface | Deep Green 50 | `#EDF4EF` | Selected options, soft status, tinted backgrounds |
| Secondary | Harvest Gold | `#D8A84E` | Warm highlights, limited promotional emphasis |
| Secondary Strong | Harvest Gold 700 | `#875E1A` | Text or icons when used on pale gold surfaces |
| Accent | Tomato Red | `#C95D45` | Earthy accent, food imagery emphasis, occasional secondary highlights |
| Accent Soft | Tomato 100 | `#F8EAE6` | Soft error-adjacent surfaces when not reserved for semantic errors |
| Background | Warm Off-White | `#FBF8F2` | Page background |
| Surface | Pure White | `#FFFFFF` | Cards, panels, dialogs, form fields |
| Surface Muted | Warm Stone | `#F3EFE7` | Secondary panels, table headers, disabled surfaces |
| Text Primary | Forest Ink | `#20312A` | Headings and body text |
| Text Secondary | Olive Grey | `#5F6C65` | Supporting text and labels |
| Text Muted | Soft Grey | `#626F69` | Low-emphasis metadata that still needs normal-text contrast |
| Border | Neutral Border | `#858C86` | Inputs and card borders; verify component boundary contrast |
| Border Strong | Stone Grey | `#707772` | Stronger visual boundaries and selected or focused controls |
| Success | Success Green | `#287A4D` | Success icons, confirmed states |
| Success Surface | Success Soft | `#EAF4EE` | Successful state backgrounds |
| Warning | Warning Amber | `#8A5711` | Pending, review, or action-required states |
| Warning Surface | Warning Soft | `#FFF4D6` | Pending state backgrounds |
| Error | Error Red | `#B33A3A` | Failures, unavailable, validation errors |
| Error Surface | Error Soft | `#FDECEC` | Error backgrounds |
| Info | Information Blue | `#315F88` | Informational notices |
| Info Surface | Information Soft | `#EDF4FA` | Informational backgrounds |
| Disabled | Disabled Grey | `#EEECE7` | Disabled buttons, fields, and surfaces |
| Disabled Text | Disabled Text | `#9A9A92` | Text on disabled controls |

### Contrast and usage rules

- These values are proposed and have been checked for WCAG contrast ratios, but they require implementation verification with real font sizes, states, and browser rendering. Do not claim overall WCAG AA conformance until the full interface is tested.
- Normal text requires 4.5:1 contrast; large text requires 3:1; informational and control icons used to communicate meaning require 3:1 against adjacent colours.
- The proposed primary text and surface combinations pass normal-text contrast.
- The proposed text colours should be used according to the verified combinations in the table below.
- Do not use a semantic or accent colour as text unless a passing foreground/background combination is shown here.
- Harvest Gold `#D8A84E` is decorative or for large accent treatment only; it is not verified for normal text.
- Tomato Red `#C95D45` is decorative or for large accent treatment only; it is not verified for normal text.
- Semantic colours should be paired with an icon and label, not colour alone.
- Red, amber, and green should not be the only means of distinguishing state.
- Harvest Gold and Tomato Red are accents, not substitutes for text contrast or semantic status colours.

### Proposed contrast verification

| Foreground | Background | Ratio | Intended use |
|---|---|---:|---|
| Forest Ink `#20312A` | Warm Off-White `#FBF8F2` | 12.91:1 | Primary text |
| Forest Ink `#20312A` | Pure White `#FFFFFF` | 13.69:1 | Primary text |
| Olive Grey `#5F6C65` | Warm Stone `#F3EFE7` | 4.79:1 | Secondary text on muted surfaces |
| Soft Grey `#626F69` | Warm Off-White `#FBF8F2` | 4.96:1 | Muted text that is still readable |
| Soft Grey `#626F69` | Pure White `#FFFFFF` | 5.25:1 | Muted text |
| White `#FFFFFF` | Deep Green `#24543A` | 8.73:1 | Primary buttons and links with green fills |
| White `#FFFFFF` | Deep Green Hover `#1B402D` | 11.55:1 | Hover and pressed green fills |
| Success Green `#287A4D` | Success Soft `#EAF4EE` | 4.69:1 | Success text or status labels |
| Warning Amber `#8A5711` | Warning Soft `#FFF4D6` | 5.55:1 | Warning text or status labels |
| Error Red `#B33A3A` | Error Soft `#FDECEC` | 5.13:1 | Error text or status labels |
| Information Blue `#315F88` | Information Soft `#EDF4FA` | 6.06:1 | Information text or status labels |
| Neutral Border `#858C86` | Pure White `#FFFFFF` | 3.45:1 | Interactive input boundary |
| Neutral Border `#858C86` | Warm Off-White `#FBF8F2` | 3.25:1 | Interactive boundary on page surfaces |
| Stone Grey `#707772` | Pure White `#FFFFFF` | 4.59:1 | Strong control boundaries and selected states |
| Deep Green `#24543A` | Pure White `#FFFFFF` | 8.73:1 | Text links and focus rings against white |
| Deep Green `#24543A` | Warm Off-White `#FBF8F2` | 8.24:1 | Text links and focus rings against page |

The Disabled Text `#9A9A92` / Disabled Grey `#EEECE7` combination is not compliant for normal text at 2.40:1 and is retained only for inactive controls that are exempt under WCAG inactive-component rules. Do not use this pair for readable or meaningful status text. Disabled controls must also retain a clear unavailable or disabled label.

### Focus and interactive-control contrast

- Primary buttons use at least 3:1 contrast between the foreground and adjacent surface. The proposed Deep Green/white combination passes.
- Every interactive control receives a 3 px Deep Green focus ring and a visible offset. Where a control is on a deep-green surface, use a white or warm-off-white ring.
- Input fields use the proposed Neutral Border `#858C86` at 1 px. The boundary passes 3:1 against both main surfaces in the verification table.
- Selected controls use Deep Green `#24543A` or Stone Grey `#707772` boundaries and a clearly changed text or icon state.
- Error fields use Error Red `#B33A3A` plus inline error text; do not rely on red border colour alone.
- Verification must include hover, pressed, selected, disabled, focus, error, and loading states at the implementation breakpoint.

### State colour usage

| State | Colour | Required visual treatment |
|---|---|---|
| Pending | Warning Amber / soft amber | Clock or spinner icon plus explicit text |
| Successful | Success Green / soft green | Check icon plus “Successful” or equivalent |
| Failed | Error Red / soft red | Alert icon plus reason and recovery action |
| Unavailable | Error Red or neutral grey | Strike-through or disabled control plus “Unavailable” |
| Action required | Warning Amber | Clear action label and deadline where applicable |
| Informational | Information Blue | Informational icon and concise explanation |

## 4. Typography

**Status:** Proposed.

### Font recommendations

- **Recommended primary font:** “Inter” or a high-quality system Sans-serif fallback.
- **Fallback stack:** `Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif`.
- **Proposed web-app philosophy:** neutral and highly readable; avoid decorative display fonts in checkout and operational interfaces.
- **Optional editorial style:** a restrained Serif may be used only for large marketing statements if later approved. The MVP can omit it to keep dependencies and visual variation low.

Do not assume a final licensed or hosted font until the project confirms its asset strategy.

### Type hierarchy

| Style | Size / line-height | Weight | Typical use |
|---|---:|---:|---|
| Display | 40 / 48 px | 700 | Limited desktop marketing headline |
| H1 | 32 / 40 px | 700 | Page title |
| H2 | 24 / 32 px | 700 | Major section |
| H3 | 20 / 28 px | 700 | Card or panel title |
| H4 | 18 / 24 px | 700 | Small section title |
| Body Large | 18 / 28 px | 400 | Introductory or important copy |
| Body | 16 / 24 px | 400 | Default copy |
| Body Medium | 16 / 24 px | 600 | Emphasised labels and values |
| Small | 14 / 20 px | 400 or 600 | Supporting text and table labels |
| Caption | 12 / 16 px | 500 | Metadata; avoid essential instructions |
| Button | 16 / 24 px | 600 | Button labels |
| Table/Utility | 14 / 20 px | 400 or 600 | Data-dense admin information |

### Mobile typography

- Use a 32 px H1 on larger screens and 28 px on mobile where necessary.
- Maintain at least 16 px for form inputs to reduce browser zoom on mobile.
- Do not reduce body copy below 14 px.
- Use 12 px only for genuinely secondary metadata.

### Numeric typography

- Tabular numerals should be used for prices, wallet balances, quantities, and table values.
- Use the Indian Rupee symbol or the documented `INR` representation consistently once currency formatting is approved.
- Keep ₹ amounts left or right aligned consistently within a list, and preserve decimal digits where useful.

## 5. Spacing and Layout System

### Spacing scale

Use an 4 px-based spacing scale:

| Token | Value | Typical use |
|---|---:|---|
| `--space-1` | 4 px | Compact icon gaps |
| `--space-2` | 8 px | Tight controls and inline spacing |
| `--space-3` | 12 px | Compact card spacing |
| `--space-4` | 16 px | Default component spacing |
| `--space-5` | 20 px | Medium content spacing |
| `--space-6` | 24 px | Section and card spacing |
| `--space-8` | 32 px | Large page spacing |
| `--space-10` | 40 px | Section separation |
| `--space-12` | 48 px | Large desktop sections |
| `--space-16` | 64 px | Marketing or empty-state separation |

### Container widths

| Context | Maximum width |
|---|---:|
| Customer content | 1280 px |
| Checkout and account content | 1120 px |
| Text-heavy article or policies | 760 px |
| Modal | 480–640 px, depending on content |
| Admin content | Full available viewport, with 24–32 px padding |

Use container gutters of 16 px on mobile, 24 px on tablet, and 32 px on desktop.

### Grid system

- 4-column grid on small phones
- 8-column grid from 640 px
- 12-column grid from 1024 px
- Use CSS grid or Tailwind grid utilities for major layout, and flex for component-level alignment

### Customer responsive layout

- Mobile: single-column catalogue and vertical product details
- Tablet: 2-column catalogue and two-column checkout
- Desktop: 3-column catalogue and 12-column content layout
- Cart summary: inline in the cart page on mobile; persistent summary panel on desktop checkout

### Admin layout

- Collapsible or off-canvas sidebar on mobile and tablet
- Fixed information-dense sidebar on desktop
- Main content in a fluid region
- Tables should become card-like lists or horizontally scrollable data tables on small screens
- Filters should wrap or open in a drawer rather than remain on a crowded toolbar

## 6. Borders, Radius and Shadows

### Radius

| Token | Value | Use |
|---|---:|---|
| `--radius-sm` | 6 px | Badges and small controls |
| `--radius-md` | 10 px | Inputs, buttons, cards |
| `--radius-lg` | 16 px | Product cards and feature panels |
| `--radius-xl` | 24 px | Featured surfaces and dialogs |
| `--radius-pill` | 999 px | Status chips and segmented controls |

Use no more than two or three radius levels within a composed view.

### Borders

- Default border: 1 px neutral border
- Strong border: 1 px strong border for selected or focused controls
- Dividers: 1 px warm stone or neutral border
- Selected card: Deep Green 700 border with a pale green background
- Error field: Error Red border plus error text
- Do not use heavy outlines for ordinary cards

### Shadows

Proposed shadows should be soft and rarely used:

| Token | Proposed value | Use |
|---|---|---|
| `--shadow-sm` | `0 1px 2px rgba(32,49,42,0.06)` | Inputs and compact cards |
| `--shadow-md` | `0 4px 12px rgba(32,49,42,0.08)` | Floating cards and menus |
| `--shadow-lg` | `0 12px 32px rgba(32,49,42,0.12)` | Modals and mobile sheets |

Avoid large decorative shadows.

## 7. Iconography and Imagery

### Iconography

- Use a consistent outline icon set across customer and admin interfaces.
- Recommended size: 16 px inside compact controls, 20 px in normal controls, 24 px for standalone emphasis.
- Do not use icons alone for destructive or important actions on mobile.
- Pair status icons with text:
  - Check: success
  - Clock: pending
  - Alert triangle: warning or failure
  - Package: order or fulfilment
  - Repeat: subscription
  - Wallet: balance
  - Lock: protected or mandatory payment step

The exact icon library is implementation-level and not confirmed.

### Imagery

- Show appetising, accurate, high-quality food photography.
- Use a consistent 4:3 or 16:10 aspect ratio for catalogue cards.
- Use a consistent crop and lighting style; prefer real product imagery over generic stock art.
- Product detail images should show the meal or vegetable preparation clearly.
- Do not imply the kit is cooked or ready-to-eat unless fully prepared is approved to mean that.
- Provide meaningful alternative text: “Paneer butter masala meal kit for 2 people,” not “Product image.”
- Decorative images can use empty alternative text.
- Show a neutral branded placeholder before approved photography is available.
- Avoid text baked into hero or product images.

### Serving-size and preparation presentation

- Serving sizes and preparation options are product/variant-specific. The `1`, `2`, and `4` person choices apply only where an approved variant supports them; they are not global product defaults.
- Display serving size as a segmented control: `1 person`, `2 people`, `4 people`.
- If a serving size is unsupported by the selected variant, hide it or disable it and label it `Unavailable`. Do not show unsupported choices as selectable.
- Display only preparation options returned or configured for the selected variant. Do not assume every product supports both options.
- Preparation options must be rendered as clearly differentiated selectable rows or chips:
  - `Fully prepared`
  - `Ready-to-cook`
- Show each option only when it is supported by the selected variant. Some variants may support one option, no configurable option, or both as approved.
- Use concise helper text only where it explains the option.
- When no preparation option is applicable, show no option selector. Preserve only the supported preparation option in the variant snapshot.
- Preserve the exact selected serving size and preparation option through the cart, checkout, order, subscription, and occurrence views.

## 8. Reusable UI Components

### Buttons

| Variant | Use | Proposed visual treatment |
|---|---|---|
| Primary | Highest-priority action | Deep Green 700 fill, white text |
| Secondary | Alternate safe action | White fill, Deep Green border/text |
| Tertiary | Low-emphasis navigation | Green text, no border |
| Destructive | Confirmed destructive action | Error Red fill or red text with confirmation |
| Disabled | Unavailable action | Disabled grey surface and disabled text |

- Minimum target size: 44 px high on touch devices.
- Primary action should remain in a thumb-reachable position on narrow screens.
- Submit buttons should prevent repeated submission and show loading text.
- Labels should describe the action: “Place COD order,” “Create subscription,” “Top up ₹1,000.”
- Destructive actions require confirmation when they affect cancellation or a financial operation.

### Inputs

- Visible label above every field.
- Placeholder text may provide an example but must not replace the label or instructions.
- Text, phone, postal-code, and numeric fields should use appropriate browser input modes.
- Show inline validation immediately after blur or submission, with field-specific text.
- Preserve entered values after errors.
- Minimum mobile height: 48 px.
- Use focus rings that remain distinct from selected and error borders.

### Selects

- Use a native select on mobile where it improves touch reliability.
- Use an accessible custom select on desktop only if it matches keyboard behavior.
- Show selected value clearly.
- Disable unsupported choices rather than allowing a selection that will fail checkout.

### Cards

- Use cards for a single product or a compact summary.
- Card headers, metadata, and actions should follow a consistent hierarchy.
- Keep data such as price and availability visually separate from the main title.
- On catalog cards, image, name, category, available serving options, and price should remain visible.
- Do not nest too many interactive elements in a single card.

### Badges and chips

- Use badges for category, availability, delivery, and status.
- Keep text short.
- Use neutral badges for categories and semantic-coloured badges for statuses.
- Product options should use selected/unselected segmented controls rather than status badges.

### Modals and sheets

- Use a modal or centred dialog for important desktop confirmation.
- Use a bottom sheet or full-height panel on mobile for selection flows when appropriate.
- Limit modal content to one focused decision.
- Provide a visible close control and support keyboard dismissal where no financial operation is underway.
- Keep destructive confirmations explicit and separate from the triggering action.
- Never silently close a pending payment or wallet top-up flow.

### Navigation

**Customer:**
- Simple top navigation or header
- Catalogue, Orders, Subscriptions, and Wallet links
- Cart badge showing line or item count
- Account access and clear sign-out behavior

**Admin:**
- Persistent or collapsible sidebar
- Clear group headings for Catalogue, Orders, Subscriptions, Payments, and Policies
- Top utility area for search and account context
- Do not hide critical pending work behind icons

### Alerts

Use a consistent four-part alert structure:

1. Icon
2. Short heading
3. Specific explanation
4. Optional recovery action

Examples:

- `Unavailable`: “This variant is no longer available. Remove it or choose another option.”
- `Pending`: “Payment is pending verification. Check status again before proceeding.”
- `Insufficient balance`: “Your wallet has ₹X. The subscription needs ₹Y. Top up the wallet before the applicable subscription processing cutoff. Topping up after the occurrence is skipped does not create or automatically process this occurrence.”
- `Failed`: “The operation could not be completed. No duplicate order was created. Try again.”

### Loading states

- Use skeletons for catalogue and list loading.
- Use inline spinners or button text for short form actions.
- Use text with a spinner for checkout or payment submission.
- Preserve the previous layout height to reduce jumps.
- Disable repeat submission for the duration of the operation.
- Do not show an artificial success state while server verification is pending.

### Empty states

Every empty state should state:

- What is empty
- Why it is empty, if known
- A practical next action

Examples:

- Empty cart: “Your cart is empty” and “Browse catalogue.”
- No wallet: “No wallet account is created yet” and “Top up wallet” only where this is permitted.
- No orders: “No orders yet” and “Browse catalogue.”
- No subscriptions: “No subscriptions yet” and “View subscriptions.”

### Confirmation and success states

- Show a clear but restrained success screen or inline confirmation.
- Include an order, subscription, or payment reference where available.
- Avoid claiming a payment succeeded until provider verification is complete.
- For online checkout, show `Payment pending` if verification is not complete.
- Use “Check status” or “Refresh status” rather than repeated payment initiation.

## 9. Customer-Facing Screens

### Home

- A compact introduction to the two product categories
- Entry points to Recipe-based Meal Kits and Fresh-cut Vegetable Kits
- A small approved featured/catalogue section
- Current availability or service-area messaging when service-area behavior is confirmed
- Clear actions to browse products

Do not add promotional claims or loyalty features before they are approved.

### Catalogue

- Category filter: Recipe-based Meal Kits, Fresh-cut Vegetable Preparation Kits
- Clear availability labels
- Product card image, name, short description, starting price or approved variant price
- Serving and preparation options only on detail or after variant selection
- Show only the serving sizes and preparation options supported by the selected product variant
- Do not present globally available options for a variant that does not support them
- Pagination or a simple approved loading pattern
- Unavailable products should remain distinguishable and cannot be selected

### Product Details

- Appetising product image
- Name and category
- Description and included items
- Preparation details
- Serving-size selector only for serving sizes supported by the selected variant
- Preparation-option selector only for preparation options supported by the selected variant
- Hide inapplicable serving-size or preparation controls rather than showing unsupported options
- Quantity control
- Server-confirmed price
- Availability state
- Clear “Add to cart” action

Cart and order views must preserve the selected variant, serving size, preparation option, quantity, and accepted price.

### Cart

- Product image and name
- Variant label
- Serving size
- Preparation option
- Quantity controls and remove action
- Line total and calculated order total
- Delivery fee or discount placeholders only as server-confirmed values
- Clear checkout call-to-action
- Unavailable item handling with a visible remove or replacement instruction

Do not calculate authoritative prices or totals in the client.

### Checkout

- Customer and delivery details
- Address selection or entry
- Delivery instructions
- Order summary
- Payment choice: cash on delivery (COD) only
- Total amount
- Final submission confirmation
- Idempotent submission behavior

**Future-scope online-payment experience — deferred beyond MVP:**

- Create the order as pending payment
- Use a clear pending-payment state
- Never claim success from a browser redirect alone
- Provide status checking and reconciliation only through approved server flows

For COD:

- Confirm COD as the selected method. Full cash is collected on delivery.

One-time wallet use is optional but the exact UI is unresolved until the wallet combination and payment rules are approved.

### Orders

- Paginated order history
- Order number, date, status, payment method, and total
- Product snapshots
- Serving size and preparation option
- Delivery details
- Exact customer-facing status labels pending approval
- Approved COD order states; online pending-payment and failed states are future-scope only

One-time orders must not offer cancellation.

### Subscriptions

- Active status and next approved occurrence
- Selected product list
- Serving size and preparation option
- Quantity
- Schedule
- Delivery address
- Wallet balance and upcoming required deduction
- Reschedule and cancel controls only before the approved cutoff
- Occurrence history with pending, created, skipped, or failed states

Insufficient-balance skips must be explicit: show scheduled date, no order created, and the insufficient balance reason.
If the customer tops up, communicate that the wallet must be funded before the applicable subscription processing cutoff. A top-up after an occurrence has already been processed with insufficient balance does not restore or automatically process that skipped occurrence.

### Wallet

Keep these three concepts visibly separate:

1. **Wallet balance:** current amount
2. **Upcoming deductions:** scheduled subscriptions and estimated approved amounts
3. **Transaction history:** append-only credits and debits

Wallet history should show:

- Transaction date
- Credit or debit
- Amount
- Balance after
- Entry type
- Linked top-up or occurrence when available

Manual top-up should show:

- Amount entry
- Pending provider state
- Success only after server/provider verification
- Failure or unavailable provider message

For a subscription with insufficient balance, wallet messaging must show the applicable subscription processing cutoff and explain that funding the wallet before that cutoff is required. A top-up completed after an occurrence has already been skipped must not claim that the skipped occurrence is restored or automatically reprocessed.

Do not expose an arbitrary wallet credit or debit action to customers.

## 10. Admin Portal Design

The admin interface should be consistent with the customer palette and typography but more data-dense and less promotional.

### Navigation and information hierarchy

Recommended sections:

- Dashboard or order queue
- Catalogue
- Orders
- Subscriptions
- Payments — deferred beyond MVP
- Policies
- Account or settings

The dashboard should not introduce unapproved metrics. If it is included for MVP, it should begin with practical COD order queues and unavailable catalogue items. Payment reconciliation and subscription metrics are deferred beyond MVP.

### Catalogue management

- Search and category filters
- Availability status
- Product name and category
- Variant list
- Serving size
- Preparation option
- Price
- Edit and availability controls
- Clear warning before publishing changes that affect existing products

Do not present `isAvailable` as inventory stock management.

### Order management

- Searchable and filterable order queue
- Status, order type, customer, payment method, total, and delivery details
- Full immutable order snapshot
- Approved manual status controls
- Disable status transitions that are not allowed
- Never expose cancellation of one-time orders

### Subscription management

- Subscription list with status, customer, schedule, next occurrence, and wallet risk
- Subscription detail with item and address snapshots
- Occurrence history
- Proposed statuses: pending, created, skipped due to insufficient balance, failed
- Administrative status changes only for approved transitions
- Do not expose raw wallet debit or occurrence creation controls

### Payment management — Deferred beyond MVP

Payment reconciliation UI, online payment records, provider references, and callback states are future-scope only. MVP order management displays COD as the payment method; full cash is collected on delivery.

### Policy management

- List of policy types
- Current approved text
- Edit, preview, and save/replace workflow
- A clear draft or published state only if approved

### Admin table patterns

- Sticky table headers on desktop
- Clear sorting and filter states
- Row actions in a menu or final column
- Avoid nested inline actions
- Empty and loading states consistent with customer views
- Pagination with page size and total count
- Confirmation dialogs for status changes or deletions that affect operations

## 11. Responsive Design

### Mobile-first rules

Customer screens are designed for a minimum 320 px viewport.

- Stack content vertically
- Use full-width primary actions
- Put critical context before secondary metadata
- Keep quantity and serving controls touch-friendly
- Use bottom sheets only for a focused choice
- Keep checkout totals visible before submission
- Avoid horizontal scrolling, except for approved data tables or image rows

### Tablet

- Customer catalogue uses two columns
- Checkout uses a summary sidebar only where the width supports it
- Product details use an image-and-information split
- Admin tables remain usable; navigation becomes collapsible
- Modals can remain centred with a maximum width

### Desktop

- Customer catalogue uses three or more columns based on container width
- Checkout uses a two-column layout with a persistent summary
- Admin uses fixed navigation and a fluid data workspace
- Avoid overly wide text lines
- Keep primary actions visible near relevant content

### Breakpoints

**Proposed Tailwind-aligned breakpoints:**

| Name | Width |
|---|---:|
| `sm` | 640 px |
| `md` | 768 px |
| `lg` | 1024 px |
| `xl` | 1280 px |
| `2xl` | 1536 px |

Do not define additional breakpoints unless a real layout requirement appears.

## 12. Accessibility Guidelines

### Structural accessibility

- Use semantic HTML landmarks: header, nav, main, section, footer.
- Use one H1 per page.
- Follow heading hierarchy without skipping levels.
- Use native buttons for actions and links for navigation.
- Use fieldset and legend for serving-size and preparation-option groups.
- Use visible focus rings for keyboard navigation.
- Do not remove focus outlines without a replacement.

### Forms and validation

- Associate labels with controls.
- Return validation through text, not colour alone.
- Connect inline errors to inputs using `aria-describedby`.
- Set `aria-invalid="true"` for invalid fields.
- Focus the first error or provide a clear error summary after submission.
- Avoid clearing financial or cart selections after a recoverable error.

### States and announcements

- Use live regions sparingly for successful actions and loading status.
- Announce pending and failure states where they are not obvious visually.
- Do not repeatedly announce unchanged wallet or cart totals.
- Use `aria-busy` for controls or regions during a short asynchronous operation.

### Interaction and motion

- Touch targets should be at least 44 × 44 px.
- Preserve layout and control size during loading.
- Respect `prefers-reduced-motion`.
- Avoid auto-rotating carousels or timed product changes.
- Do not use animation to communicate a payment or wallet success unless the server state is verified.

### Content and imagery

- Use meaningful alternative text for product images.
- Use decorative empty alternative text for purely visual images.
- Preserve contrast for status badges and supporting text.
- Do not convey “2 people” or “Ready-to-cook” through colour alone.
- Keep policies and important operational terms in readable text, not image-only content.

## 13. Design Tokens

The following proposed CSS custom property names support future Tailwind configuration or direct CSS variables. Values are proposed and require visual approval.

### Colour and surface tokens

| Token | Proposed value |
|---|---|
| `--color-brand-primary` | `#24543A` |
| `--color-brand-primary-hover` | `#1B402D` |
| `--color-brand-primary-subtle` | `#EDF4EF` |
| `--color-brand-secondary` | `#D8A84E` |
| `--color-brand-accent` | `#C95D45` |
| `--color-background` | `#FBF8F2` |
| `--color-surface` | `#FFFFFF` |
| `--color-surface-muted` | `#F3EFE7` |
| `--color-text-primary` | `#20312A` |
| `--color-text-secondary` | `#5F6C65` |
| `--color-text-muted` | `#626F69` |
| `--color-border` | `#858C86` |
| `--color-border-strong` | `#707772` |
| `--color-success` | `#287A4D` |
| `--color-success-surface` | `#EAF4EE` |
| `--color-warning` | `#8A5711` |
| `--color-warning-surface` | `#FFF4D6` |
| `--color-error` | `#B33A3A` |
| `--color-error-surface` | `#FDECEC` |
| `--color-info` | `#315F88` |
| `--color-info-surface` | `#EDF4FA` |
| `--color-disabled` | `#EEECE7` |
| `--color-disabled-text` | `#9A9A92` |

### Typography tokens

| Token | Proposed value |
|---|---|
| `--font-family-sans` | `Inter, ui-sans-serif, system-ui, sans-serif` |
| `--font-size-display` | `40px` |
| `--font-size-h1` | `32px` |
| `--font-size-h2` | `24px` |
| `--font-size-h3` | `20px` |
| `--font-size-h4` | `18px` |
| `--font-size-body-lg` | `18px` |
| `--font-size-body` | `16px` |
| `--font-size-small` | `14px` |
| `--font-size-caption` | `12px` |
| `--line-height-display` | `48px` |
| `--line-height-h1` | `40px` |
| `--line-height-h2` | `32px` |
| `--line-height-h3` | `28px` |
| `--line-height-body` | `24px` |
| `--line-height-small` | `20px` |
| `--font-weight-regular` | `400` |
| `--font-weight-medium` | `500` |
| `--font-weight-semibold` | `600` |
| `--font-weight-bold` | `700` |

### Spacing, radius, and shadow tokens

| Token | Proposed value |
|---|---|
| `--space-1` | `4px` |
| `--space-2` | `8px` |
| `--space-3` | `12px` |
| `--space-4` | `16px` |
| `--space-5` | `20px` |
| `--space-6` | `24px` |
| `--space-8` | `32px` |
| `--space-10` | `40px` |
| `--space-12` | `48px` |
| `--space-16` | `64px` |
| `--radius-sm` | `6px` |
| `--radius-md` | `10px` |
| `--radius-lg` | `16px` |
| `--radius-xl` | `24px` |
| `--radius-pill` | `999px` |
| `--shadow-sm` | `0 1px 2px rgba(32,49,42,0.06)` |
| `--shadow-md` | `0 4px 12px rgba(32,49,42,0.08)` |
| `--shadow-lg` | `0 12px 32px rgba(32,49,42,0.12)` |

### Layout and control tokens

| Token | Proposed value |
|---|---|
| `--container-customer` | `1280px` |
| `--container-checkout` | `1120px` |
| `--container-policy` | `760px` |
| `--gutter-mobile` | `16px` |
| `--gutter-tablet` | `24px` |
| `--gutter-desktop` | `32px` |
| `--control-height-mobile` | `48px` |
| `--control-height-default` | `44px` |
| `--touch-target-min` | `44px` |
| `--border-width` | `1px` |
| `--focus-ring-width` | `3px` |

## 14. Unresolved Design Decisions

The following remain unresolved in the source documentation and must not be presented as confirmed:

1. Final brand name mark, logo, brand guidelines, and visual assets.
2. Final font licensing and hosting decision.
3. Final approval of the proposed colour palette and accent colours.
4. Exact customer-facing order-status names and allowed status transitions.
5. Exact subscription status names and schedule representation.
6. Exact subscription cadence, renewal timing, end-date behavior, and recurrence format.
7. Exact meaning and presentation of “fully prepared” versus cooking and ready-to-eat terminology.
8. Exact delivery fee, pricing, discount, coupon, tax, and invoice presentation.
9. Currency formatting and allowed top-up amounts.
10. Whether one-time wallet usage is supported in the UI and how split payments may work.
11. Payment-provider name, checkout flow, redirect design, and provider status labels.
12. Wallet top-up limits and timing for pending states.
13. Subscription cutoff display in customer timezone and 12 AM cut-off interpretation.
14. Customer notification channels and how updates appear in-app.
15. Service-area and pin-code availability presentation.
16. Product imagery, card proportions, and whether photography is approved.
17. Product substitution, removal, freshness, and unavailable-item messaging.
18. Refund, cancellation, failed-delivery, and reversal policy copy.
19. Administrative role permissions and any role-specific navigation.
20. Dashboard metrics and whether they should be included in the MVP.
21. Exact inventory fields and stock-management workflow.
22. Whether policy documents are displayed in drawers or dedicated pages.
23. Final breakpoints and density for the admin portal.