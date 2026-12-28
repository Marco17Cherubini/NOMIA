# Roadmap

Phases follow technical risk: assumptions that could invalidate the architecture are tested first. A phase ends when
its requirements in the [specification](../requirements/spec.md) are verified, as recorded in
[progress.md](../progress.md).

| Phase | Content | Exit condition |
|---|---|---|
| 0 Assessment | Repository, tools, constraints | Plan and blockers known |
| 1 Foundation | Prompt archive, documentation, decisions, build, CI | Clean checkout builds and tests |
| 2 Feasibility | Encrypted persistence, documents, backup, module isolation, first shared screen | Proven on Android **and** iOS |
| 3 Security and persistence | Key storage, application lock, migrations, backup flow with files | Security tests on devices |
| 4 Design system and Workspace | Tokens, components, navigation, module management, themes, accessibility | W01 verified |
| 5 Inventory | Food, shopping list, recipes, meal plan, statistics, Health & Medicines | F01, H01 verified |
| 6 Finance | Plans, dashboard, income, expenses, savings, investments | P01, A05–A07 verified |
| 7 Schedule | Calendar, travel, scheduling engine, wardrobe, notifications | S01, A08–A10 verified |
| 8 Documents | Archive, lifecycle, proposals, financial documents | D01, A11 verified |
| 9 Tax foundations | Income projection, scenarios, versioned rules | T01, A12 verified |
| 10 Final verification | End-to-end, performance, security, accessibility, devices | All scenarios pass on both platforms |

## Deferred to later releases

Custom modules, advanced Danish tax simulation, other tax jurisdictions, online recipe import, encrypted cloud
backup, synchronization between devices, automatic market quotations, time- and money-weighted returns, live
navigation.
