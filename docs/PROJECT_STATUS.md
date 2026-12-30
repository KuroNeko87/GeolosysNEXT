# Project status: 1.21.1

Updated 2026-12-30 UTC. This branch: `fork/1.21.1`. Version 7.3.1, NeoForge 21.1.248.

| | |
|---|---|
| Last verified milestone | [M4](milestones/M4.md): deposits can be changed without programming |
| Next milestone | [N2](milestones/N2.md): played in a real pack |
| Automated checks | 45 of 45 pass, see [TEST_MATRIX.md](TEST_MATRIX.md) |
| Playable now | 47 deposits, 30 of the ores added by this fork, by-products, copper, iron and gold prospector's picks, samples, Field Manual with Patchouli |
| Open gates | Hand-played world, dedicated server from the official installer, world upgraded from 1.20.1, Immersive Engineering recipes, a pack maker following the guide unaided (T-AUTHOR) |
| Open issues | See [ISSUE_REGISTER.md](ISSUE_REGISTER.md) |
| Next action | Install the jar in a copy of the 1.21.1 test pack and follow [milestones/N2.md](milestones/N2.md) |

## Where records live

| Topic | File |
|---|---|
| Plan, audit and handoff of each milestone | `docs/milestones/<ID>.md`, one file per milestone from [the template](milestones/TEMPLATE.md). It replaces separate `plans/` and `audits/` folders |
| Scope and order | [ROADMAP.md](ROADMAP.md) |
| Decisions, issues, tests | [DECISION_LOG.md](DECISION_LOG.md), [ISSUE_REGISTER.md](ISSUE_REGISTER.md), [TEST_MATRIX.md](TEST_MATRIX.md) |
| Inventories | [parity.csv](parity.csv), [config-map.csv](config-map.csv), [dependencies.csv](dependencies.csv), [compat-matrix.csv](compat-matrix.csv) |
| How it works, datapacks, migration | [ARCHITECTURE.md](ARCHITECTURE.md), [wiki/Datapacks.md](wiki/Datapacks.md), [PORTING.md](../PORTING.md) |
| Ideas for later | [MODERNIZATION_BACKLOG.md](MODERNIZATION_BACKLOG.md) |
| Guide for players and pack makers | [wiki/Home.md](wiki/Home.md), exported by `scripts/package_docs.py` |
| Licensing, release | [LICENSE_AUDIT.md](LICENSE_AUDIT.md), [release/CHECKLIST.md](release/CHECKLIST.md) |

Each branch describes only its own version. `fork/1.21.1` continues from `fork/1.20.1`, so decisions and issues up to N0 are shared history.

## How the milestones map to the porting phases

| Phase | Covered by | Still open |
|---|---|---|
| Assessment, setup | M0, N0 | - |
| Code, data and datapacks | M1, M2, N1, M3, M4 | - |
| Tests and tools | M2 to M4 | - |
| Integrations | M4: only shared tags and mod conditions are tested | Patchouli pages, Immersive Engineering, recipe viewers: N2 |
| Audit | M2 (deposits, drops), M4 (settings, datapacks) | Report on every row of [parity.csv](parity.csv): R1 |
| Guide | M4 | Walkthrough by a person: N2 |
| Release candidate, publication | - | R1. Needs approval by KuroNeko87 |
