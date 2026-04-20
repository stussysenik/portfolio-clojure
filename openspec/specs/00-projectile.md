# Projectile: Designer's OS Portfolio

> **ID**: `00-projectile`
> **Type**: Projectile (Root Specification)
> **Status**: Active
> **Version**: 1.0.0
> **Created**: 2024-04-20
> **Author**: Portfolio Team

---

## 🎯 Summary

A **Designer's OS** - A spatial programming environment built with Electric Clojure + XTDB that redefines the portfolio as a living, malleable system rather than a static website.

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│  Designer's OS Portfolio                                           │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │                    ELECTRIC CLJ V3                           │ │
│  │  ┌─────────────┐      ┌─────────────┐      ┌─────────────┐  │ │
│  │  │  Server     │      │   Client    │      │   Shared    │  │ │
│  │  │ (JVM)       │◄────►│ (Browser)   │◄────►│  Compile    │  │ │
│  │  └─────────────┘      └─────────────┘      │   Targets    │  │ │
│  │                                          └─────────────┘  │ │
│  └─────────────────────────────────────────────────────────────┘ │
│                            │                                 │
│                            ▼                                 │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │                      DATA LAYER                              │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │ │
│  │  │   XTDB v2   │  │  Sanity.io  │  │   WASM Modules      │  │ │
│  │  │  Bitemporal │  │   CMS       │  │  (Ada/Fortran)      │  │ │
│  │  │  Database  │  │   (Blog)    │  │   (Compute)         │  │ │
│  │  └─────────────┘  └─────────────┘  └─────────────────────┘  │ │
│  └─────────────────────────────────────────────────────────────┘ │
│                            │                                 │
│                            ▼                                 │
│  ┌─────────────────────────────────────────────────────────────┐ │
│  │                    PRESENTATION                              │ │
│  │  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │ │
│  │  │  Garden     │  │  Three.js   │  │   Electric DOM      │  │ │
│  │  │    CSS      │  │   WebGL    │  │   Hiccup → HTML     │  │ │
│  │  └─────────────┘  └─────────────┘  └─────────────────────┘  │ │
│  └─────────────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🎯 Vision

To create a **living portfolio** that isn't just a showcase of work, but a **demonstration of a new paradigm** for building interactive digital experiences:

1. **Everything is an Object** - Smalltalk philosophy: All UI elements are inspectable and editable
2. **Erase the Network** - Electric: Server and client feel like one continuous system
3. **Time Travel** - XTDB: Explore the evolution of the portfolio itself
4. **Spatial Programming** - 3D: Design in three dimensions, not flat pages
5. **Malleability** - The system is the tool: Modify it while it's running

---

## 🚀 Objectives

### Primary
- [ ] Build a fully functional portfolio using Electric Clojure + XTDB
- [ ] Demonstrate real-time collaboration capabilities
- [ ] Implement bitemporal time-travel UI
- [ ] Create Smalltalk-inspired property inspector
- [ ] Enable WASM computation (Ada + Fortran) in browser

### Secondary
- [ ] Showcase 3D spatial interface with semantic zoom
- [ ] Implement guest note-taking in 3D space
- [ ] Deploy to Railway.app and Fly.io
- [ ] Document the entire process as a case study

---

## 📋 Requirements

### Functional
- [ ] Portfolio renders all sections correctly
- [ ] Three.js scenes load and animate
- [ ] XTDB persists all data with bitemporal support
- [ ] Time slider allows scrubbing through history
- [ ] Property inspector shows any object's data
- [ ] Live edit mode allows modifying content
- [ ] Multiplayer collaboration works in real-time

### Non-Functional
- [ ] Fast initial page load (< 2s)
- [ ] Responsive design (mobile to desktop)
- [ ] Accessible (keyboard navigation, screen readers)
- [ ] SEO-friendly (metadata, sitemap)
- [ ] Offline-capable (with service worker)

---

## 🎨 Design Principles

1. **Malleability First**: Every element should be inspectable and editable
2. **Time as a First-Class Citizen**: History should be explorable, not hidden
3. **Spatial Metaphor**: Use 3D space for organization, not just 2D grids
4. **Minimal Abstraction**: Users should understand what they're seeing
5. **Real-Time by Default**: Collaboration should be seamless and instant

---

## 📊 Success Metrics

| Metric | Target | Measurement |
|--------|--------|-------------|
| Page Load Time | < 2s | Lighthouse |
| Lighthouse Score | > 90 | Lighthouse |
| Time to Interactive | < 3s | Lighthouse |
| Bundle Size | < 1MB | Build analysis |
| Concurrent Users | 100+ | Load testing |
| Time Travel Accuracy | 100% | XTDB query tests |

---

## 📚 Constraints

### Technical
- Must use Electric Clojure v3
- Must use XTDB v2
- Must support Three.js
- Must work with Garden CSS
- Must run in modern browsers (Chrome, Firefox, Safari, Edge)

### Operational
- Must deploy to Railway.app
- Must deploy to Fly.io
- Must use Docker for containerization
- Must use GitHub for version control
- Must use conventional commits

### Business
- Must be open source (MIT license)
- Must be maintainable by small team
- Must be extensible for future features
- Must showcase design engineering capabilities

---

## 🔗 Dependencies

### External
- Electric Clojure: https://github.com/hyperfiddle/electric
- XTDB: https://xtdb.com
- Three.js: https://threejs.org
- Garden: https://github.com/noprompt/garden
- Sanity.io: https://www.sanity.io

### Internal
- See `deps.edn` for Clojure dependencies
- See `package.json` for JavaScript dependencies

---

## 🎯 Stakeholders

| Role | Responsibility | Contact |
|------|---------------|---------|
| Project Lead | Overall direction, architecture | @stussysenik |
| Developers | Implementation, code quality | team@portfolio.clojure |
| Designers | UI/UX, visual design | design@portfolio.clojure |
| Users | Feedback, testing | N/A |

---

## 📅 Timeline

| Phase | Duration | Start Date | End Date | Status |
|-------|----------|------------|----------|--------|
| Phase 0 | 1 week | 2024-04-13 | 2024-04-20 | ✅ Complete |
| Phase 1 | 2 weeks | 2024-04-20 | 2024-05-04 | ✅ Complete |
| Phase 2 | 3 weeks | 2024-05-04 | 2024-05-25 | 🔄 In Progress |
| Phase 3 | 2 weeks | 2024-05-25 | 2024-06-08 | ⏳ Not Started |
| Phase 4 | 1 week | 2024-06-08 | 2024-06-15 | ⏳ Not Started |

**Total Estimated Duration**: 9 weeks

---

## 💰 Resources

| Resource | Allocation | Status |
|----------|------------|--------|
| Development Time | 9 weeks | In Progress |
| Hosting Cost | $20/month | Not Started |
| Domain Name | $10/year | TBD |
| CI/CD Minutes | 2000/month | Available |

---

## 🎓 Risks & Mitigations

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| Electric Clojure instability | Low | High | Use stable version, active community |
| XTDB learning curve | Medium | Medium | Documentation, examples |
| Three.js performance | Medium | Medium | Optimize scenes, use WebGL2 |
| WASM compilation issues | Medium | Medium | Test early, use proven compilers |
| Scope creep | High | Medium | Strict phase boundaries |

---

## ✅ Acceptance Criteria

This spec is considered **complete** when:

- [x] Vision and objectives are clearly defined
- [x] Architecture is documented
- [x] Requirements are enumerated
- [x] Constraints are identified
- [x] Stakeholders are defined
- [x] Timeline is established
- [x] Risks are assessed

---

## 📝 Changelog

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0.0 | 2024-04-20 | @me | Initial specification |

---

## 🔗 Related Specifications

- `01-electric-runtime.md` - Electric Clojure configuration
- `02-xtdb-schema.md` - XTDB database schema
- `03-frontend-architecture.md` - Frontend component structure
- `04-migration-plan.md` - Migration from Squint to Electric

---

## 🎯 Next Steps

1. Review and approve this projectile spec
2. Begin Phase 2: Component migration
3. Create detailed specs for each subsystem
