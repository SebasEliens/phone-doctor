# 0001. Record architecture decisions

- Status: accepted
- Date: 2026-11-30

## Context

This is a portfolio project that will be read by reviewers and by coding agents. Choices about sampling,
storage and estimation are hard to reverse and easy to forget the reasons for.

## Decision

We keep lightweight Architecture Decision Records (Michael Nygard's format) in `docs/adr/`, numbered
sequentially, one decision per file, copied from `template.md`. An ADR is required for any decision that would
be expensive to change later (storage schema strategy, sampling approach, estimator families, new libraries).

## Consequences

Reasons survive. Superseded ADRs are kept and marked, not deleted.
