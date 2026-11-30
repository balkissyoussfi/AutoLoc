package tn.esprit.autoloc.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private IClientRepository repository;

    @InjectMocks
    private ClientServiceImpl service;

    private Client clientValide() {
        Client client = new Client();
        client.setNom("Youssfi");
        client.setPrenom("Balkiss");
        client.setEmail("balkiss@esprit.tn");
        client.setTelephone("71000000");
        client.setNumPermis("123456");
        client.setDateInscription(LocalDate.of(2026, 1, 15));
        return client;
    }

    @Test
    void create_devraitEnregistrerUnClientValide() {
        Client client = clientValide();
        when(repository.save(client)).thenReturn(client);

        Client resultat = service.create(client);

        assertThat(resultat).isSameAs(client);
        verify(repository).save(client);
    }

    @Test
    void create_devraitRefuserUnIdentifiantDejaPresent() {
        Client client = clientValide();
        client.setIdClient(1L);

        assertThatThrownBy(() -> service.create(client))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Client");

        verifyNoInteractions(repository);
    }

    @Test
    void create_devraitRefuserUnClientInvalide() {
        Client client = clientValide();
        client.setEmail("  ");

        assertThatThrownBy(() -> service.create(client))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("invalide");

        verifyNoInteractions(repository);
    }

    @Test
    void findById_devraitRetournerLeClient() {
        Client client = clientValide();
        when(repository.findById(1L)).thenReturn(Optional.of(client));

        assertThat(service.findById(1L)).isSameAs(client);
    }

    @Test
    void findById_devraitLeverUneExceptionSiLeClientEstAbsent() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void findAll_devraitRetournerTousLesClients() {
        when(repository.findAll()).thenReturn(List.of(clientValide()));

        assertThat(service.findAll()).hasSize(1);
    }

    @Test
    void update_devraitCopierLesChampsSurLEntiteExistante() {
        Client existant = clientValide();
        existant.setIdClient(1L);

        Client modification = clientValide();
        modification.setNom("Nouveau");
        modification.setTelephone("71999999");

        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(existant)).thenReturn(existant);

        Client resultat = service.update(1L, modification);

        assertThat(resultat.getNom()).isEqualTo("Nouveau");
        assertThat(resultat.getTelephone()).isEqualTo("71999999");
        verify(repository).save(existant);
    }

    @Test
    void update_devraitRefuserUnClientInvalide() {
        Client existant = clientValide();
        Client modification = clientValide();
        modification.setNumPermis(null);

        when(repository.findById(1L)).thenReturn(Optional.of(existant));

        assertThatThrownBy(() -> service.update(1L, modification))
                .isInstanceOf(IllegalArgumentException.class);

        verify(repository, org.mockito.Mockito.never()).save(modification);
    }

    @Test
    void deleteById_devraitSupprimerUnClientExistant() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteById(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteById_devraitLeverUneExceptionSiLeClientEstAbsent() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
