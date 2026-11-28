package org.airdesktop.servicelocator.reseau

import org.airdesktop.servicelocator.modele.Genre
import org.airdesktop.servicelocator.modele.Identifiant
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Confier un domaine — `PUT /v1/domaines/{d}/hebergeur` ou `DELETE` : la requête que le transport réel envoie. **Le
 * champ du repli part toujours** (décision 113) : un `PUT` sans lui le retirerait.
 */
class ConfianceDUnDomaineEssais {
    private val d = Identifiant(Genre.DOMAINE, ByteArray(16) { 3 })
    private val speedy = Identifiant(Genre.ANNUAIRE, ByteArray(16) { 7 })

    @Test
    fun confierEnvoieLAnnuairePuisLeRepliDansLOrdreQueLAnnuaireLit() {
        val (methode, chemin, corps) = ConfianceDUnDomaine.requete(d, speedy, repliAuxRacines = true)
        assertEquals("PUT", methode)
        assertEquals("/v1/domaines/${d.texte}/hebergeur", chemin)
        // À l'octet : `Hebergeur::decoder` (asl-api) lit `annuaire`, puis `roots_fallback`, et rien d'autre.
        assertEquals("""{"annuaire":"${speedy.texte}","roots_fallback":true}""", corps)
        val lu = JSONObject(corps!!)
        assertEquals(speedy.texte, lu.getString("annuaire"))
        assertTrue(lu.getBoolean("roots_fallback"))
    }

    @Test
    fun unRepliRefuseSEcritAussiEnToutesLettres() {
        val (_, _, corps) = ConfianceDUnDomaine.requete(d, speedy, repliAuxRacines = false)
        assertEquals("""{"annuaire":"${speedy.texte}","roots_fallback":false}""", corps)
        assertFalse(JSONObject(corps!!).getBoolean("roots_fallback"))
    }

    @Test
    fun rendreAuxRacinesEstUnDeleteSansCorps() {
        for (repli in listOf(true, false)) {
            val (methode, chemin, corps) = ConfianceDUnDomaine.requete(d, null, repli)
            assertEquals("DELETE", methode)
            assertEquals("/v1/domaines/${d.texte}/hebergeur", chemin)
            assertNull(corps)
        }
    }
}
