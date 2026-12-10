// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import java.util.ArrayList;
import java.util.List;

import griglia.Griglia;

/**
 * Il computer che vince se può, altrimenti blocca. Fra le mosse valide sceglie, in quest'ordine:
 * 1. una mossa che vince la partita;
 * 2. se non c'è, una mossa che vince un tris piccolo;
 * 3. se non c'è, una mossa che blocca: una casella dove l'avversario, se ci giocasse lui,
 *    vincerebbe quel tris piccolo;
 * 4. se non c'è, una mossa valida qualunque.
 * Se a un passo le mosse buone sono più di una, ne sceglie una qualunque.
 */
public class VinceOBlocca implements Giocatore {

    @Override
    public Mossa scegli(UltimateTris partita) {
        List<Mossa> valide = new ArrayList<>();
        for (int rg = 0; rg < 3; rg++) {
            for (int cg = 0; cg < 3; cg++) {
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        if (partita.isValida(rg, cg, r, c)) valide.add(new Mossa(rg, cg, r, c));
                    }
                }
            }
        }

        List<Mossa> mosseVincentiTrisPiccolo = new ArrayList<>();
        List<Mossa> mosseBloccanti = new ArrayList<>();
        for(Mossa m : valide){
            if(vincePartita(m, partita)){
                return m;
            }
            if(vinceTrisPiccolo(m, partita)){
                mosseVincentiTrisPiccolo.add(m);
            }
            else if(bloccaMossa(m, partita)){
                mosseBloccanti.add(m);
            }
        }
        if(!mosseVincentiTrisPiccolo.isEmpty()){
            return mosseVincentiTrisPiccolo.get(0);
        }
        if(!mosseBloccanti.isEmpty()){
            return mosseBloccanti.get(0);
        }
        return valide.get(0);
    }

    /**
     * true se la mossa fa vincere la partita, false altrimenti 
     */
    private boolean vincePartita(Mossa mossa, UltimateTris partita){
        Griglia<Segno> vincitoriTrisPiccoli = new Griglia<>(3, 3);

        // copia dei vincitori di ciascun tris piccolo in vincitoriTrisPiccoli
        for (int rg = 0; rg < 3; rg++) {
            for (int cg = 0; cg < 3; cg++) {
                if(partita.getVincitore(rg, cg) != null)
                    vincitoriTrisPiccoli.metti(rg, cg, partita.getVincitore(rg, cg));
            }
        }
        if(!vinceTrisPiccolo(mossa, partita))
            return false;
        return isVincenteTris(mossa.rigaGrande(), mossa.colonnaGrande(), vincitoriTrisPiccoli, partita.getTurno());
    }

    /**
     * true se la mossa fa vincere il tris piccolo, false altrimenti 
     */
    private boolean vinceTrisPiccolo(Mossa mossa, UltimateTris partita){
        Griglia<Segno> trisPiccolo = copiaTrisPiccolo(mossa.rigaGrande(), mossa.colonnaGrande(), partita);

        return isVincenteTris(mossa.riga(), mossa.colonna(), trisPiccolo, partita.getTurno());
    }
  
    /**
     * true se la mossa blocca la vittoria avversaria del tris piccolo
     */
    private boolean bloccaMossa(Mossa mossa, UltimateTris partita){
        Griglia<Segno> trisPiccolo = copiaTrisPiccolo(mossa.rigaGrande(), mossa.colonnaGrande(), partita);

        return isVincenteTris(mossa.riga(), mossa.colonna(), trisPiccolo, partita.getTurno().altro());
    }

    /**
     * true se la mossa fa vincere il tris, false altrimenti
     */
    private boolean isVincenteTris(int riga, int colonna, Griglia<Segno> tris, Segno turno){
        tris.metti(riga, colonna, turno);
        if(tris.tris() == turno)
            return true;
        return false;
    }

    /**
     * crea una copia del tris piccolo (rg, cg)
    */
    private Griglia<Segno> copiaTrisPiccolo(int rg, int cg, UltimateTris partita){
        Griglia<Segno> copia = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if(partita.get(rg, cg, r, c) != null){
                    copia.metti(r, c, partita.get(rg, cg, r, c));
                }
            }
        }
        return copia;
    }
}
