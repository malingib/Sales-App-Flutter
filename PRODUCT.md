# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Field sales representatives** managing leads, transactions, and commissions on the go
- **Sales supervisors** tracking team performance and sales data
- **Phone distributors** managing inventory and distribution networks across regions

## Product Purpose

MobiWave Sales OS is a multi-tenant SaaS platform that enables field sales teams and phone distribution networks to manage leads, track sales, handle inventory, and process commissions — all from a single mobile-first web interface.

## Positioning

Specialized for mobile device distribution chains — unlike generic CRMs, MobiWave understands the unique workflows of phone distribution: regional inventory allocation, distributor tier management, device-specific commission structures, and field-to-office handoff patterns.

## Operating Context

- Field reps work from mobile devices in varying connectivity conditions
- Sales data flows between native Android capabilities and web interface via platform channels
- Distribution networks operate across regions with tiered pricing and commission rules
- Daily workflows include lead capture, transaction recording, inventory checks, and commission tracking

## Capabilities and Constraints

- Flutter web application wrapping existing MobiWave Sales OS backend
- Platform channels bridge to native Android for device-specific features
- Multi-tenant architecture supports multiple organizations
- Dashboard, Sales, Leads, Products, and More screens currently implemented as placeholders
- Material Design 3 theming with light/dark mode support

## Brand Commitments

Starting fresh — no existing brand constraints. Design freely.

## Evidence on Hand

- Flutter web scaffold with Material 3 theming in `lib/main.dart`
- Platform channel integration for native Android bridge (`com.aistudio.mobiwaveos/native`)
- Placeholder screens for Dashboard, Sales, Leads, Products, and More

## Product Principles

1. Field-first design — every interaction optimized for mobile, one-handed use, and variable connectivity
2. Distribution-native workflows — built for phone distribution chains, not retrofitted from generic CRM
3. Multi-tenant clarity — clean separation between organizations without visual complexity
4. Data visibility — real-time access to sales, inventory, and commission data without friction
5. Native bridge leverage — use platform channels to access device capabilities when web alone isn't enough
