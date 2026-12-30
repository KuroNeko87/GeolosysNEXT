# Project status: 1.20.1

Updated 2026-12-30 UTC. This branch: `fork/1.20.1`. Version 7.3.2, Forge 47.1.106.

| | |
|---|---|
| Last verified milestone | [M4](milestones/M4.md): deposits can be changed without programming |
| Next milestone | [R1](milestones/R1.md): release check of the finished jar |
| Automated checks | 48 of 48 pass, see [TEST_MATRIX.md](TEST_MATRIX.md) |
| Playable now | 47 deposits, 30 of the ores added by this fork, by-products, copper, iron and gold prospector's picks, samples, Field Manual with Patchouli |
| Open gates | Acceptance and publication by KuroNeko87. Untested: dedicated server from the official installer, a pack maker following the guide unaided (T-AUTHOR) |
| Open issues | See [ISSUE_REGISTER.md](ISSUE_REGISTER.md) |
| Next action | Accept [the comparison](audits/PARITY_GATE.md), then follow [the release checklist](release/CHECKLIST.md) |

## Where records live

| Topic | File |
|---|---|
| Plan, audit and handoff of each milestone | `docs/milestones/<ID>.md`, one file per milestone from [the template](milestones/TEMPLATE.md). It replaces separate `plans/` and `audits/` folders |
| Scope and order | [ROADMAP.md](ROADMAP.md) |
| Decisions, issues, tests | [DECISION_LOG.md](DECISION_LOG.md), [ISSUE_REGISTER.md](ISSUE_REGISTER.md), [TEST_MATRIX.md](TEST_MATRIX.md) |
| Inventories | [parity.csv](parity.csv), [config-map.csv](config-map.csv), [dependencies.csv](dependencies.csv), [compat-matrix.csv](compat-matrix.csv) |
| How it works, datapacks | [ARCHITECTURE.md](ARCHITECTURE.md), [wiki/Datapacks.md](wiki/Datapacks.md) |
| Ideas for later | [MODERNIZATION_BACKLOG.md](MODERNIZATION_BACKLOG.md) |
| Guide for players and pack makers | [wiki/Home.md](wiki/Home.md), exported by `scripts/package_docs.py` |
| Licensing, release | [LICENSE_AUDIT.md](LICENSE_AUDIT.md), [release/CHECKLIST.md](release/CHECKLIST.md) |

Each branch describes only its own version. `fork/1.21.1` continues from `fork/1.20.1`, so decisions and issues up to N0 are shared history.

## How the milestones map to the porting phases

| Phase | Covered by | Still open |
|---|---|---|
| Assessment, setup | M0 | - |
| Code, data and datapacks | M1, M2, M3, M4 | - |
| Tests and tools | M2 to M4 | - |
| Integrations | M4: only shared tags and mod conditions are tested | Patchouli pages, Immersive Engineering, recipe viewers: R1 |
| Audit | M2 (deposits, drops), M4 (settings, datapacks) | Acceptance of the [comparison](audits/PARITY_GATE.md) by KuroNeko87 |
| Guide | M4 | Walkthrough by a person: R1 |
| Release candidate, publication | - | R1. Needs approval by KuroNeko87 |
