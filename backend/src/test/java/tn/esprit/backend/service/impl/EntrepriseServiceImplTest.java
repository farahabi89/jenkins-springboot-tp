package tn.esprit.backend.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    private EntrepriseRepository entrepriseRepository;

    @InjectMocks
    private EntrepriseServiceImpl entrepriseService;

    private Entreprise uneEntreprise() {
        return Entreprise.builder().id(1L).nom("ESPRIT").adresse("Tunis").build();
    }

    @Test
    void addEntreprise_enregistreEtRetourneLEntreprise() {
        Entreprise entreprise = uneEntreprise();
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        Entreprise resultat = entrepriseService.addEntreprise(entreprise);

        assertSame(entreprise, resultat);
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void updateEntreprise_enregistreLesModifications() {
        Entreprise entreprise = uneEntreprise();
        entreprise.setNom("ESPRIT School");
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);

        Entreprise resultat = entrepriseService.updateEntreprise(entreprise);

        assertEquals("ESPRIT School", resultat.getNom());
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void deleteEntreprise_appelleLeRepositoryAvecLId() {
        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_retourneLEntrepriseTrouvee() {
        Entreprise entreprise = uneEntreprise();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));

        Entreprise resultat = entrepriseService.getEntrepriseById(1L);

        assertSame(entreprise, resultat);
    }

    @Test
    void getEntrepriseById_retourneNullSiInexistante() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(entrepriseService.getEntrepriseById(99L));
    }

    @Test
    void getAllEntreprises_retourneLaListe() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(uneEntreprise(), uneEntreprise()));

        List<Entreprise> resultat = entrepriseService.getAllEntreprises();

        assertEquals(2, resultat.size());
        verify(entrepriseRepository).findAll();
    }
}