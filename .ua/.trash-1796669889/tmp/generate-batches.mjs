import fs from 'fs';
import path from 'path';

const projectRoot = process.argv[2];
const uaDir = path.join(projectRoot, '.ua');
const batchesData = JSON.parse(fs.readFileSync(path.join(uaDir, 'intermediate', 'batches.json'), 'utf8'));

const fileMeta = {
  'src/main/java/com/example/library/Controller/BookController.java': {
    summary: 'REST controller exposing endpoints for creating, querying, updating, deleting, and assigning authors to books.',
    tags: ['api-handler', 'rest-controller', 'books'],
    complexity: 'moderate',
  },
  'src/main/java/com/example/library/Service/BookService.java': {
    summary: 'Service layer implementing book business logic, DTO-to-entity mapping, author assignment, and repository queries.',
    tags: ['service', 'business-logic', 'books'],
    complexity: 'moderate',
  },
  'src/main/java/com/example/library/dto/BookDTO.java': {
    summary: 'Data Transfer Object for book requests and responses with Jakarta Bean Validation constraints.',
    tags: ['data-model', 'dto', 'validation'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/entity/BookEntity.java': {
    summary: 'JPA entity mapping the books table with auditing support and a many-to-one relationship to AuthorEntity.',
    tags: ['data-model', 'jpa-entity', 'database'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/repository/BookRepository.java': {
    summary: 'Spring Data JPA repository providing derived queries for searching books by title, publication date, and author.',
    tags: ['repository', 'data-access', 'jpa'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/Controller/AuthorController.java': {
    summary: 'REST controller handling CRUD and name-search endpoints for library authors.',
    tags: ['api-handler', 'rest-controller', 'authors'],
    complexity: 'moderate',
  },
  'src/main/java/com/example/library/Service/AuthorService.java': {
    summary: 'Service layer managing author CRUD operations, name search, and deletion constraints when books exist.',
    tags: ['service', 'business-logic', 'authors'],
    complexity: 'moderate',
  },
  'src/main/java/com/example/library/advices/ResourceNotFoundException.java': {
    summary: 'Custom runtime exception thrown when a requested book or author resource cannot be found.',
    tags: ['exception', 'error-handling', 'advices'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/dto/AuthorDTO.java': {
    summary: 'Data Transfer Object for author payloads with validation rules and nested book references.',
    tags: ['data-model', 'dto', 'validation'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/Controller/AuditComntroller.java': {
    summary: 'REST controller using Hibernate Envers AuditReader to retrieve historical revisions of author entities.',
    tags: ['api-handler', 'auditing', 'envers'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/entity/AuthorEntity.java': {
    summary: 'JPA entity representing authors with Hibernate Envers auditing and a one-to-many relationship to books.',
    tags: ['data-model', 'jpa-entity', 'database'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/repository/AuthorRepository.java': {
    summary: 'Spring Data JPA repository for author persistence and case-insensitive name search.',
    tags: ['repository', 'data-access', 'jpa'],
    complexity: 'simple',
  },
  'README.md': {
    summary: 'Project documentation covering overview, features, tech stack, layered architecture, and database ER diagram.',
    tags: ['documentation', 'entry-point', 'overview'],
    complexity: 'moderate',
  },
  'mvnw.cmd': {
    summary: 'Windows batch wrapper script for running Maven builds without a pre-installed Maven binary.',
    tags: ['build-system', 'maven', 'script'],
    complexity: 'moderate',
  },
  'pom.xml': {
    summary: 'Maven project descriptor configuring Spring Boot 4.1.1, Java 21, Spring Data JPA, MySQL, Lombok, ModelMapper, and Envers.',
    tags: ['configuration', 'build-system', 'maven'],
    complexity: 'moderate',
  },
  '.gitattributes': {
    summary: 'Git attributes configuration enforcing consistent line endings across platforms.',
    tags: ['configuration', 'git', 'repository'],
    complexity: 'simple',
  },
  '.mvn/wrapper/maven-wrapper.properties': {
    summary: 'Maven wrapper properties specifying the distribution URL and wrapper version.',
    tags: ['configuration', 'build-system', 'maven'],
    complexity: 'simple',
  },
  'mvnw': {
    summary: 'Unix shell wrapper script for executing Maven builds reproducibly.',
    tags: ['build-system', 'maven', 'script'],
    complexity: 'moderate',
  },
  'src/main/java/com/example/library/Config/AppConfig.java': {
    summary: 'Spring configuration class defining ModelMapper and JPA AuditorAware bean providers.',
    tags: ['config', 'dependency-injection', 'spring'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/LibraryManagementApplication.java': {
    summary: 'Main Spring Boot application entry point enabling JPA auditing and bootstrapping the context.',
    tags: ['entry-point', 'spring-boot', 'application'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/advices/ApiError.java': {
    summary: 'Model representing structured API error payloads with HTTP status, message, and sub-errors.',
    tags: ['error-handling', 'response-model', 'advices'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/advices/ApiResponse.java': {
    summary: 'Generic API response envelope wrapping data, error details, and timestamp for all endpoints.',
    tags: ['response-model', 'envelope', 'advices'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/advices/GlobalExceptionHandler.java': {
    summary: 'Global @RestControllerAdvice translating validation, not-found, data-integrity, and server exceptions into ApiResponse errors.',
    tags: ['error-handling', 'middleware', 'advices'],
    complexity: 'moderate',
  },
  'src/main/java/com/example/library/advices/GlobalResponseHandler.java': {
    summary: 'ResponseBodyAdvice wrapping controller return values into the standard ApiResponse envelope.',
    tags: ['middleware', 'response-wrapper', 'advices'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/auth/AuditorAwareImpl.java': {
    summary: 'Spring Data AuditorAware implementation supplying the current auditor identity for entity audit fields.',
    tags: ['auditing', 'jpa', 'auth'],
    complexity: 'simple',
  },
  'src/main/java/com/example/library/entity/AuditableEntity.java': {
    summary: 'MappedSuperclass providing createdDate, updatedDate, createdBy, and updatedBy audit fields for JPA entities.',
    tags: ['data-model', 'auditing', 'base-class'],
    complexity: 'simple',
  },
  'src/main/resources/application.properties': {
    summary: 'Spring Boot runtime configuration for MySQL datasource, Hibernate JPA settings, and Actuator endpoints.',
    tags: ['configuration', 'database', 'spring-boot'],
    complexity: 'simple',
  },
  'src/test/java/com/example/library/LibraryManagementApplicationTests.java': {
    summary: 'Spring Boot integration smoke test verifying that the application context loads cleanly.',
    tags: ['test', 'spring-boot', 'integration-test'],
    complexity: 'simple',
  },
};

function nodeTypeForCategory(cat) {
  if (cat === 'config') return 'config';
  if (cat === 'docs') return 'document';
  return 'file';
}

for (const batch of batchesData.batches) {
  const idx = batch.batchIndex;
  const extractPath = path.join(uaDir, 'tmp', `ua-file-extract-results-${idx}.json`);
  const extractData = JSON.parse(fs.readFileSync(extractPath, 'utf8'));
  const resultByPath = new Map(extractData.results.map(r => [r.path, r]));

  const nodes = [];
  const edges = [];

  for (const f of batch.files) {
    const nType = nodeTypeForCategory(f.fileCategory);
    const fileNodeId = `${nType}:${f.path}`;
    const meta = fileMeta[f.path] || {
      summary: `Project file ${path.basename(f.path)} (${f.language}).`,
      tags: [f.fileCategory, f.language],
      complexity: f.sizeLines > 200 ? 'complex' : f.sizeLines > 50 ? 'moderate' : 'simple',
    };

    nodes.push({
      id: fileNodeId,
      type: nType,
      name: path.basename(f.path),
      filePath: f.path,
      summary: meta.summary,
      tags: meta.tags,
      complexity: meta.complexity,
    });

    // 1:1 imports edges
    const imports = (batch.batchImportData && batch.batchImportData[f.path]) || [];
    for (const imp of imports) {
      edges.push({
        source: fileNodeId,
        target: `file:${imp}`,
        type: 'imports',
        direction: 'forward',
        weight: 0.7,
      });
    }

    // Sub-file nodes from extract-structure
    const res = resultByPath.get(f.path);
    if (res && f.fileCategory === 'code') {
      for (const cls of res.classes || []) {
        const lineCount = (cls.endLine || 0) - (cls.startLine || 0) + 1;
        const isSignificant = lineCount >= 20 || (cls.methods && cls.methods.length >= 2) || f.path.endsWith('.java');
        if (!isSignificant) continue;
        const clsId = `class:${f.path}:${cls.name}`;
        nodes.push({
          id: clsId,
          type: 'class',
          name: cls.name,
          filePath: f.path,
          lineRange: [cls.startLine, cls.endLine],
          summary: `${cls.name} class in ${path.basename(f.path)}.`,
          tags: meta.tags.slice(0, 3),
          complexity: lineCount > 100 ? 'moderate' : 'simple',
        });
        edges.push({ source: fileNodeId, target: clsId, type: 'contains', direction: 'forward', weight: 1.0 });
        edges.push({ source: fileNodeId, target: clsId, type: 'exports', direction: 'forward', weight: 0.8 });
      }

      const seenFns = new Set();
      for (const fn of res.functions || []) {
        const lineCount = (fn.endLine || 0) - (fn.startLine || 0) + 1;
        if (lineCount < 10) continue;
        if (seenFns.has(fn.name)) continue;
        seenFns.add(fn.name);
        const fnId = `function:${f.path}:${fn.name}`;
        nodes.push({
          id: fnId,
          type: 'function',
          name: fn.name,
          filePath: f.path,
          lineRange: [fn.startLine, fn.endLine],
          summary: `Method ${fn.name} in ${path.basename(f.path)}.`,
          tags: meta.tags.slice(0, 3),
          complexity: lineCount > 40 ? 'moderate' : 'simple',
        });
        edges.push({ source: fileNodeId, target: fnId, type: 'contains', direction: 'forward', weight: 1.0 });
      }
    }
  }

  // Add cross-file semantic edges per batch
  if (idx === 1) {
    edges.push(
      { source: 'file:src/main/java/com/example/library/Controller/BookController.java', target: 'file:src/main/java/com/example/library/Service/BookService.java', type: 'calls', direction: 'forward', weight: 0.8 },
      { source: 'file:src/main/java/com/example/library/Service/BookService.java', target: 'file:src/main/java/com/example/library/repository/BookRepository.java', type: 'calls', direction: 'forward', weight: 0.8 },
      { source: 'class:src/main/java/com/example/library/entity/BookEntity.java:BookEntity', target: 'class:src/main/java/com/example/library/entity/AuditableEntity.java:AuditableEntity', type: 'inherits', direction: 'forward', weight: 0.9 }
    );
  } else if (idx === 2) {
    edges.push(
      { source: 'file:src/main/java/com/example/library/Controller/AuthorController.java', target: 'file:src/main/java/com/example/library/Service/AuthorService.java', type: 'calls', direction: 'forward', weight: 0.8 },
      { source: 'file:src/main/java/com/example/library/Service/AuthorService.java', target: 'file:src/main/java/com/example/library/repository/AuthorRepository.java', type: 'calls', direction: 'forward', weight: 0.8 }
    );
  } else if (idx === 3) {
    edges.push(
      { source: 'class:src/main/java/com/example/library/entity/AuthorEntity.java:AuthorEntity', target: 'class:src/main/java/com/example/library/entity/AuditableEntity.java:AuditableEntity', type: 'inherits', direction: 'forward', weight: 0.9 }
    );
  } else if (idx === 4) {
    edges.push(
      { source: 'document:README.md', target: 'file:src/main/java/com/example/library/LibraryManagementApplication.java', type: 'documents', direction: 'forward', weight: 0.5 },
      { source: 'document:README.md', target: 'file:src/main/java/com/example/library/Controller/BookController.java', type: 'documents', direction: 'forward', weight: 0.5 },
      { source: 'document:README.md', target: 'file:src/main/java/com/example/library/Controller/AuthorController.java', type: 'documents', direction: 'forward', weight: 0.5 },
      { source: 'config:pom.xml', target: 'file:src/main/java/com/example/library/LibraryManagementApplication.java', type: 'configures', direction: 'forward', weight: 0.6 },
      { source: 'file:mvnw.cmd', target: 'config:pom.xml', type: 'depends_on', direction: 'forward', weight: 0.6 }
    );
  } else if (idx === 5) {
    edges.push(
      { source: 'config:src/main/resources/application.properties', target: 'file:src/main/java/com/example/library/LibraryManagementApplication.java', type: 'configures', direction: 'forward', weight: 0.6 },
      { source: 'config:.mvn/wrapper/maven-wrapper.properties', target: 'file:mvnw', type: 'configures', direction: 'forward', weight: 0.6 },
      { source: 'file:mvnw', target: 'config:pom.xml', type: 'depends_on', direction: 'forward', weight: 0.6 },
      { source: 'file:src/main/java/com/example/library/LibraryManagementApplication.java', target: 'file:src/test/java/com/example/library/LibraryManagementApplicationTests.java', type: 'tested_by', direction: 'forward', weight: 0.5 }
    );
  }

  const outPath = path.join(uaDir, 'intermediate', `batch-${idx}.json`);
  fs.writeFileSync(outPath, JSON.stringify({ nodes, edges }, null, 2));
  console.log(`Wrote ${outPath}: ${nodes.length} nodes, ${edges.length} edges`);
}
