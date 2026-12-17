package com.template.modules.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.template.common.exception.BadRequestException;
import com.template.common.exception.NotFoundException;
import com.template.modules.example.dto.CreateExampleRequest;
import com.template.modules.example.dto.ExampleResponse;
import com.template.modules.example.dto.UpdateExampleRequest;
import com.template.modules.example.services.ExampleService;
import org.junit.jupiter.api.Test;

class ExampleServiceTest {

  @Test
  void performsFullCrudLifecycle() {
    ExampleService service = new ExampleService();
    assertFalse(service.findAll().isEmpty());

    ExampleResponse created =
        service.create(new CreateExampleRequest("  Test Item  ", "  Desc  ", null));
    assertNotNull(created.id());
    assertEquals("Test Item", created.title());
    assertEquals("Desc", created.description());
    assertTrue(created.active());

    ExampleResponse fetched = service.findById(created.id());
    assertEquals(created.id(), fetched.id());

    ExampleResponse updated =
        service.update(created.id(), new UpdateExampleRequest("Updated", null, false));
    assertEquals("Updated", updated.title());
    assertEquals("Desc", updated.description());
    assertFalse(updated.active());

    service.delete(created.id());
    assertThrows(NotFoundException.class, () -> service.findById(created.id()));
  }

  @Test
  void rejectsInvalidRequests() {
    ExampleService service = new ExampleService();

    assertThrows(
        BadRequestException.class,
        () -> service.create(new CreateExampleRequest("   ", "desc", true)));
    assertThrows(
        BadRequestException.class,
        () -> service.update("ex-1", new UpdateExampleRequest(null, null, null)));
    assertThrows(NotFoundException.class, () -> service.delete("does-not-exist"));
  }
}
