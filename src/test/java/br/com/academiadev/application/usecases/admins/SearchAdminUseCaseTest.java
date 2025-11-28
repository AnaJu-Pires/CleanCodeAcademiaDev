package br.com.academiadev.application.usecases.admins;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import br.com.academiadev.domain.exceptions.BusinessException;
import br.com.academiadev.application.repositories.AdminRepository;
import br.com.academiadev.domain.entities.Admin;

@ExtendWith(MockitoExtension.class)
public class SearchAdminUseCaseTest {
    
    @Mock
    private AdminRepository repository;

    @InjectMocks
    private SearchAdminUseCase useCase; 

    @Test
    void shouldSearchAdmin() {
        Admin admin = new Admin("Carlos", "carlos@admin.com");
        when(repository.findByEmail("carlos@admin.com")).thenReturn(Optional.of(admin));

        Admin result = useCase.execute("carlos@admin.com");


        assertNotNull(result);
        assertEquals("Carlos", result.getName());
        assertEquals("carlos@admin.com", result.getEmail());
        assertEquals("Admin", result.getRole()); 

        verify(repository, times(1)).findByEmail("carlos@admin.com");
    }

    @Test
    void shouldThrowExceptionWhenAdminNotFound() {
        when(repository.findByEmail("naoexiste@admin.com")).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> {
            useCase.execute("naoexiste@admin.com");
        });
        
    }
}