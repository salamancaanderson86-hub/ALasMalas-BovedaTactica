package com.alasmalas.bovedatactica.service;

import com.alasmalas.bovedatactica.exception.RecursoNoEncontradoException;
import com.alasmalas.bovedatactica.model.Contrato;
import com.alasmalas.bovedatactica.model.FraseCastigo;
import com.alasmalas.bovedatactica.repository.FraseCastigoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FraseCastigoService {

    // Frases por defecto, iguales a FRASES_DEFAULT del prototipo HTML.
    public static final List<String> FRASES_DEFAULT = List.of(
            "DONDE ESTA TU HONOR, BASURA?",
            "EL ARRIENDO NO SE PAGA SOLO.",
            "OTRA EXCUSA PARA LA COLECCION.",
            "TU FUTURO YO ACABA DE PERDER LA PACIENCIA.",
            "SE VENCIO EL TIEMPO. SE VENCIO TU PALABRA.",
            "LA DISCIPLINA NO TOMA DIAS LIBRES, SOLDADO.",
            "ESO PASA CUANDO TE CREES TUS PROPIAS EXCUSAS.",
            "NADIE VIENE A RESCATARTE DE ESTO. PAGA.",
            "TU BOVEDA CRECE. TU PALABRA SE ENCOGE.",
            "SEGUISTE DURMIENDO Y TU META SE FUE SIN TI.",
            "MISION CAIDA. IGUAL QUE TUS EXCUSAS DE AYER.",
            "EL SISTEMA NO NEGOCIA. TU TAMPOCO DEBERIAS."
    );

    @Autowired
    private FraseCastigoRepository fraseCastigoRepository;

    /**
     * Equivalente al arreglo inicial frases:[...FRASES_DEFAULT] al firmar el contrato.
     */
    @Transactional
    public void sembrarFrasesDefault(Contrato contrato) {
        for (String texto : FRASES_DEFAULT) {
            fraseCastigoRepository.save(new FraseCastigo(contrato, texto));
        }
    }

    /**
     * Equivalente a agregarFrase().
     */
    @Transactional
    public void agregarFrase(Contrato contrato, String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("La frase no puede estar vacia");
        }
        fraseCastigoRepository.save(new FraseCastigo(contrato, texto.trim()));
    }

    /**
     * Equivalente a quitarFrase(i): no se permite dejar la lista vacia.
     */
    @Transactional
    public Contrato quitarFrase(Long fraseId) {
        FraseCastigo frase = fraseCastigoRepository.findById(fraseId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la frase con id " + fraseId));
        long total = fraseCastigoRepository.findByContratoId(frase.getContrato().getId()).size();
        if (total <= 1) {
            throw new IllegalStateException("Debe quedar al menos una frase de castigo");
        }
        Contrato contrato = frase.getContrato();
        fraseCastigoRepository.delete(frase);
        return contrato;
    }

    /**
     * Equivalente a restaurarFrases(): vuelve a las FRASES_DEFAULT.
     */
    @Transactional
    public void restaurarFrasesPorDefecto(Contrato contrato) {
        List<FraseCastigo> actuales = fraseCastigoRepository.findByContratoId(contrato.getId());
        fraseCastigoRepository.deleteAll(actuales);
        sembrarFrasesDefault(contrato);
    }

    public List<FraseCastigo> listar(Long contratoId) {
        return fraseCastigoRepository.findByContratoId(contratoId);
    }
}
