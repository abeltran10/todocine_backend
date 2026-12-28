package com.todocine.service.impl;

import com.abeltran.exceptions.ForbiddenException;
import com.abeltran.service.impl.BaseServiceImpl;
import com.todocine.dao.ActividadDAO;
import com.todocine.dao.UsuarioDAO;
import com.todocine.dto.response.ActividadDTO;
import com.todocine.dto.response.Paginator;
import com.todocine.entities.Actividad;
import com.todocine.entities.Usuario;
import com.todocine.enums.TipoActividad;
import com.todocine.service.ActividadService;
import com.todocine.utils.mapper.ActividadMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.todocine.utils.Constants.TIMELINE_PAGE_SIZE;
import static com.todocine.utils.Constants.USER_FORBIDDEN;

@Service
public class ActividadServiceImpl extends BaseServiceImpl implements ActividadService {

    @Autowired
    private ActividadDAO actividadDAO;

    @Autowired
    private UsuarioDAO usuarioDAO;

    @Override
    @Transactional
    public void guardarActividad(Usuario usuario,
                                 TipoActividad tipoActividad,
                                 Long referenciaId,
                                 String titulo,
                                 String posterPath,
                                 String detalleExtra) {

        Actividad actividad = new Actividad();

        actividad.setUsuario(usuario);
        actividad.setTipo(tipoActividad);
        actividad.setReferenciaId(referenciaId);
        actividad.setTituloReferencia(titulo);
        actividad.setPosterPath(posterPath);
        actividad.setDetalleExtra(detalleExtra);

        actividadDAO.save(actividad);
    }

    @Override
    @Transactional(readOnly = true)
    public Paginator<ActividadDTO> getActividadSeguidores(int page) {
        Paginator<ActividadDTO> paginator = new Paginator<>();
        Pageable pageable = PageRequest.of(page - 1, TIMELINE_PAGE_SIZE);

        Usuario usuario = usuarioDAO.findById(getCurrentUsername())
                .orElseThrow(() -> new ForbiddenException(USER_FORBIDDEN));
        List<Usuario> siguiendo = usuario.getSiguiendo();

        Page<Actividad> timeline = actividadDAO.findByUsuarioInOrderByFechaCreacionDesc(siguiendo, pageable);
        List<ActividadDTO> actividadDTOS = timeline.getContent().stream().map(ActividadMapper::toDTO).toList();

        if (!actividadDTOS.isEmpty()) {
            paginator.setResults(actividadDTOS);
            paginator.setPage(page);
            paginator.setTotalPages(timeline.getTotalPages());
            paginator.setTotalResults((int)timeline.getTotalElements());
        }

        return paginator;
    }


}
