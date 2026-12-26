package com.todocine.service.impl;

import com.abeltran.service.impl.BaseServiceImpl;
import com.todocine.dao.ListaDAO;
import com.todocine.dao.UsuarioDAO;
import com.todocine.dao.ValoracionListaDAO;
import com.todocine.dto.request.ValoracionListaReqDTO;
import com.todocine.dto.response.ValoracionListaDTO;
import com.todocine.entities.Lista;
import com.todocine.entities.Usuario;
import com.todocine.entities.ValoracionLista;
import com.todocine.entities.ValoracionListaId;
import com.todocine.enums.TipoActividad;
import com.abeltran.exceptions.*;
import com.todocine.service.ActividadService;
import com.todocine.service.ValoracionListaService;
import com.todocine.utils.mapper.ValoracionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static com.todocine.utils.Constants.*;

@Service
public class ValoracionListaServiceImpl extends BaseServiceImpl implements ValoracionListaService {

    @Autowired
    private ValoracionListaDAO valoracionListaDAO;

    @Autowired
    private ListaDAO listaDAO;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Autowired
    private ActividadService actividadService;

    @Override
    @Transactional
    public ValoracionListaDTO guardarValoracionLista(Long listaId, ValoracionListaReqDTO valoracionListaReqDTO) {
        ValoracionLista valoracionLista = null;
        boolean exist = true;
        Usuario usuario = usuarioDAO.findById(valoracionListaReqDTO.getUsername()).orElse(null);

        if (!listaId.equals(valoracionListaReqDTO.getListaId())) {
            throw new BadRequestException(ID_NOT_MATCH);
        }

        if (usuario != null && getCurrentUsername().equals(usuario.getUsername())) {

            Lista lista = listaDAO.findById(valoracionListaReqDTO.getListaId()).orElseThrow(() -> new NotFoundException(LISTA_NOT_FOUND));

            ValoracionListaId id = new ValoracionListaId(usuario, lista);
            valoracionLista = valoracionListaDAO.findById(id).orElse(null);

            if (valoracionLista == null) {
                valoracionLista = new ValoracionLista(id);
                valoracionLista.setFecha(LocalDateTime.now());

                exist = false;
            }

            valoracionLista.setComentario(valoracionListaReqDTO.getComentario());
            valoracionLista.setPuntuacion(valoracionListaReqDTO.getPuntuacion());

            String detalleExtra = buildDetalleExtra(exist, valoracionLista);
            actividadService.guardarActividad(usuario, TipoActividad.VALORACION_LISTA, lista.getId(), lista.getNombre(),
                    null, detalleExtra);
                            ;

            return ValoracionMapper.toDTO(valoracionListaDAO.save(valoracionLista));

        } else {
            throw new ForbiddenException(USER_FORBIDDEN);
        }
    }

    @Override
    public List<ValoracionListaDTO> getListaValoraciones(Long listaId) {
        Lista lista = listaDAO.findById(listaId).orElseThrow(() -> new NotFoundException(LISTA_NOT_FOUND));

        if (!getCurrentUsername().equals(lista.getUsuario().getUsername()) && !lista.getPublica())
            throw new ForbiddenException(USER_FORBIDDEN);

        List<ValoracionLista> valoracionListaList = valoracionListaDAO.findByIdListaId(lista.getId());

        return valoracionListaList.stream().map(ValoracionMapper::toDTO).toList();

    }

    private String buildDetalleExtra(boolean exist, ValoracionLista valoracionLista) {
        String detalleExtra = exist ?  "Ha editado la valoración de la lista." : "Ha añadido una valoración a la lista.";
        String puntuacion = " Puntuación: " +  valoracionLista.getPuntuacion() + "/5";
        String comentario = valoracionLista.getComentario() != null && !valoracionLista.getComentario().isBlank()
                ? "; Comentario: " + valoracionLista.getComentario()
                : "";

        return detalleExtra + puntuacion + comentario;
    }
}
