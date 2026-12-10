/*
 * Projet : PharmaGarde / MediTrack
 * Fichier : ValidationTest.java
 * Description : Tests unitaires JUnit des regles de validation (Validation.java)
 * Responsable(s) :
 * - Ait Ahmiddouch Salma
 * - El Fatimi Hind
 * - Hibti Yassmine
 */
package com.example.pharmagarde;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidationTest {

    @Test
    public void email_valide() {
        assertTrue(Validation.emailValide("demo@pharmagarde.ma"));
        assertTrue(Validation.emailValide("salma.ait@gmail.com"));
    }

    @Test
    public void email_invalide() {
        assertFalse(Validation.emailValide(""));
        assertFalse(Validation.emailValide("salma"));
        assertFalse(Validation.emailValide("salma@"));
        assertFalse(Validation.emailValide("salma@gmail"));
        assertFalse(Validation.emailValide("@gmail.com"));
        assertFalse(Validation.emailValide(null));
    }

    @Test
    public void motDePasse() {
        assertTrue(Validation.motDePasseValide("abc123"));
        assertFalse(Validation.motDePasseValide("abc12"));
        assertFalse(Validation.motDePasseValide("abcdefgh"));
        assertFalse(Validation.motDePasseValide("12345678"));
        assertFalse(Validation.motDePasseValide(null));
    }

    @Test
    public void nom() {
        assertTrue(Validation.nomValide("Salma Ait Ahmiddouch"));
        assertTrue(Validation.nomValide("Jean-Pierre O'Neil"));
        assertFalse(Validation.nomValide("A"));
        assertFalse(Validation.nomValide("1234"));
        assertFalse(Validation.nomValide("<script>"));
    }

    @Test
    public void telephone() {
        assertTrue(Validation.telephoneValide(""));
        assertTrue(Validation.telephoneValide("0612345678"));
        assertTrue(Validation.telephoneValide("06 12 34 56 78"));
        assertTrue(Validation.telephoneValide("+212612345678"));
        assertFalse(Validation.telephoneValide("12345"));
        assertFalse(Validation.telephoneValide("0112345678"));
    }

    @Test
    public void quantite() {
        assertEquals(1, Validation.quantite("1"));
        assertEquals(20, Validation.quantite("20"));
        assertEquals(0, Validation.quantite("0"));
        assertEquals(0, Validation.quantite("21"));
        assertEquals(0, Validation.quantite("-3"));
        assertEquals(0, Validation.quantite("abc"));
        assertEquals(0, Validation.quantite(""));
        assertEquals(0, Validation.quantite("99999999999999"));
    }

    @Test
    public void dateHeure() {
        long maintenant = java.time.LocalDateTime.of(2026, 12, 9, 12, 0)
                .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertTrue(Validation.dateHeureFuture("10/12/2026", "09:30", maintenant));
        assertFalse(Validation.dateHeureFuture("08/12/2026", "09:30", maintenant));
        assertFalse(Validation.dateHeureFuture("31/02/2026", "09:30", maintenant));
        assertFalse(Validation.dateHeureFuture(null, "09:30", maintenant));
    }
}
