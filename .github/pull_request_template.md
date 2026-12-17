## Summary

<!-- Describe what this PR changes and why -->

## Type of Change

- [ ] `feat`: New feature or endpoint
- [ ] `fix`: Bug fix
- [ ] `refactor`: Code refactoring without behavior change
- [ ] `docs`: Documentation update
- [ ] `chore`: Build, tooling, or dependency update

## Checklist

- [ ] Every new/updated endpoint has `@OpenApi` annotations (`io.javalin.openapi.OpenApi`) and verified in `/docs` & `/docs-json`
- [ ] No `javax.*` imports, legacy Swagger 1/2 libraries, or `System.out.println` calls
- [ ] Unit/integration tests added or updated (`npm test`)
- [ ] `npm run format`, `npm run type-check`, `npm run lint`, and `npm run build` all pass
- [ ] `.env.example` updated if any environment variable was added or changed
