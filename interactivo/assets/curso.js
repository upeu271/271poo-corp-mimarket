/* Utilidades compartidas de las explicaciones interactivas · POO MiMarket (SysVentas)
 * Sin dependencias. Funciona abriendo el HTML con doble clic (file://).
 * Requiere que antes se cargue assets/calendario.js (window.CURSO). */
(function () {
  'use strict';

  var PREFIJO = 'poo-mimarket:';
  var SVG = 'http://www.w3.org/2000/svg';

  // ---------- Almacenamiento seguro (localStorage puede estar bloqueado) ----------
  var almacen = {
    leer: function (clave, porDefecto) {
      try {
        var v = window.localStorage.getItem(PREFIJO + clave);
        return v === null ? porDefecto : JSON.parse(v);
      } catch (e) { return porDefecto; }
    },
    guardar: function (clave, valor) {
      try { window.localStorage.setItem(PREFIJO + clave, JSON.stringify(valor)); } catch (e) { /* sin persistencia */ }
    },
    borrar: function (clave) {
      try { window.localStorage.removeItem(PREFIJO + clave); } catch (e) { /* nada */ }
    }
  };

  function nn(n) { return String(n).padStart(2, '0'); }

  // ---------- Progreso por sesión ----------
  // { pasosVistos: [0,1,...], totalPasos: n, quiz: { correctas, total } }
  function claveSesion(n) { return 'sesion-' + nn(n); }
  var progreso = {
    de: function (n) {
      return almacen.leer(claveSesion(n), { pasosVistos: [], totalPasos: 0, quiz: null });
    },
    actualizar: function (n, cambio) {
      var p = progreso.de(n);
      cambio(p);
      almacen.guardar(claveSesion(n), p);
      return p;
    },
    // Porcentaje 0..100: 70 % recorrido + 30 % quiz.
    porcentaje: function (n) {
      var p = progreso.de(n);
      var rec = p.totalPasos ? p.pasosVistos.length / p.totalPasos : 0;
      var qz = p.quiz && p.quiz.total ? p.quiz.correctas / p.quiz.total : 0;
      return Math.round((rec * 0.7 + qz * 0.3) * 100);
    },
    borrar: function (n) { almacen.borrar(claveSesion(n)); }
  };

  // ---------- Tema claro / oscuro ----------
  function aplicarTema(tema) {
    document.documentElement.setAttribute('data-tema', tema);
    var b = document.querySelector('[data-accion="tema"]');
    if (b) {
      b.setAttribute('aria-pressed', tema === 'oscuro' ? 'true' : 'false');
      b.textContent = tema === 'oscuro' ? '☀️ Claro' : '🌙 Oscuro';
    }
  }
  function iniciarTema() {
    var guardado = almacen.leer('tema', null);
    var sistema = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches ? 'oscuro' : 'claro';
    aplicarTema(guardado || sistema);
    var b = document.querySelector('[data-accion="tema"]');
    if (b) b.addEventListener('click', function () {
      var nuevo = document.documentElement.getAttribute('data-tema') === 'oscuro' ? 'claro' : 'oscuro';
      almacen.guardar('tema', nuevo);
      aplicarTema(nuevo);
    });
  }

  // ---------- Utilidades DOM ----------
  function el(etiqueta, atributos, hijos) {
    var n = document.createElement(etiqueta);
    Object.keys(atributos || {}).forEach(function (k) {
      if (k === 'texto') n.textContent = atributos[k];
      else if (k === 'html') n.innerHTML = atributos[k];
      else n.setAttribute(k, atributos[k]);
    });
    (hijos || []).forEach(function (h) { if (h) n.appendChild(h); });
    return n;
  }
  function svg(etiqueta, atributos, texto) {
    var n = document.createElementNS(SVG, etiqueta);
    Object.keys(atributos || {}).forEach(function (k) { n.setAttribute(k, atributos[k]); });
    if (texto !== undefined) n.textContent = texto;
    return n;
  }
  function escapar(s) {
    return String(s).replace(/[&<>"]/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c];
    });
  }
  // Dinero en céntimos enteros para evitar errores de coma flotante en los laboratorios.
  function soles(centimos) {
    var s = (Math.abs(centimos) / 100).toFixed(2);
    return (centimos < 0 ? '-' : '') + 'S/ ' + s;
  }

  // ---------- Diagrama de nodos ----------
  // def: { ancho, alto, nodos: [{id, x, y, w, h, texto, sub}], flechas: [[desde, hasta, 'ida'|'vuelta']] }
  function diagrama(svgRaiz, def) {
    var gF = svgRaiz.querySelector('[data-flechas]');
    var gN = svgRaiz.querySelector('[data-nodos]');
    svgRaiz.setAttribute('viewBox', '0 0 ' + def.ancho + ' ' + def.alto);
    var porId = {};
    def.nodos.forEach(function (n) {
      var w = n.w || 150, h = n.h || 56;
      var g = svg('g', { class: 'nodo', 'data-id': n.id });
      g.appendChild(svg('rect', { x: n.x - w / 2, y: n.y - h / 2, width: w, height: h, rx: 10 }));
      g.appendChild(svg('text', { x: n.x, y: n.sub ? n.y - 3 : n.y + 5 }, n.texto));
      if (n.sub) g.appendChild(svg('text', { class: 'sub', x: n.x, y: n.y + 15 }, n.sub));
      gN.appendChild(g);
      porId[n.id] = { g: g, x: n.x, y: n.y, w: w, h: h };
    });
    // Punto donde el segmento desde el centro del nodo hacia (dx, dy) cruza el borde del rectángulo.
    function borde(n, dx, dy) {
      var tx = dx ? (n.w / 2 + 3) / Math.abs(dx) : Infinity;
      var ty = dy ? (n.h / 2 + 3) / Math.abs(dy) : Infinity;
      var t = Math.min(tx, ty);
      return [n.x + dx * t, n.y + dy * t];
    }
    var pares = {};
    (def.flechas || []).forEach(function (f) { pares[f[0] + '>' + f[1]] = true; });
    var flechas = (def.flechas || []).map(function (f) {
      var a = porId[f[0]], b = porId[f[1]];
      var dx = b.x - a.x, dy = b.y - a.y;
      var p1 = borde(a, dx, dy), p2 = borde(b, -dx, -dy);
      // Solo se separan las flechas que tienen su pareja de vuelta.
      if (pares[f[1] + '>' + f[0]]) {
        var len = Math.sqrt(dx * dx + dy * dy) || 1, off = f[2] === 'vuelta' ? 7 : -7;
        var ox = -dy / len * off, oy = dx / len * off;
        p1 = [p1[0] + ox, p1[1] + oy]; p2 = [p2[0] + ox, p2[1] + oy];
      }
      var linea = svg('line', { class: 'flecha ' + (f[2] || 'ida'), x1: p1[0], y1: p1[1], x2: p2[0], y2: p2[1], 'marker-end': 'url(#punta)' });
      gF.appendChild(linea);
      return { desde: f[0], hasta: f[1], tipo: f[2] || 'ida', linea: linea };
    });
    var visitados = {};
    return {
      marcar: function (activos) {
        activos = activos || [];
        Object.keys(porId).forEach(function (id) {
          var act = activos.indexOf(id) >= 0;
          if (act) visitados[id] = true;
          porId[id].g.classList.toggle('activo', act);
          porId[id].g.classList.toggle('visitado', !act && !!visitados[id]);
        });
        flechas.forEach(function (f) {
          f.linea.classList.toggle('activa', activos.indexOf(f.desde) >= 0 && activos.indexOf(f.hasta) >= 0);
        });
      }
    };
  }

  // ---------- Recorrido paso a paso ----------
  // opciones: { sesion, pasos: [{titulo, html, activos}], diagrama, alMostrar(i, paso) }
  function recorrido(raiz, opciones) {
    var pasos = opciones.pasos;
    var titulo = raiz.querySelector('[data-paso-titulo]');
    var cuerpo = raiz.querySelector('[data-paso-cuerpo]');
    var numero = raiz.querySelector('[data-paso-numero]');
    var ant = raiz.querySelector('[data-paso="anterior"]');
    var sig = raiz.querySelector('[data-paso="siguiente"]');
    var puntos = raiz.querySelector('[data-paso-puntos]');
    var lienzo = raiz.querySelector('svg.diagrama');
    var dib = opciones.diagrama && lienzo ? diagrama(lienzo, opciones.diagrama) : null;
    var actual = 0;

    progreso.actualizar(opciones.sesion, function (p) { p.totalPasos = pasos.length; });

    var botones = pasos.map(function (paso, i) {
      var b = el('button', { type: 'button', 'aria-label': 'Paso ' + (i + 1) + ': ' + paso.titulo, texto: String(i + 1) });
      b.addEventListener('click', function () { ir(i); });
      puntos.appendChild(b);
      return b;
    });

    function marcarVistos() {
      var vistos = progreso.de(opciones.sesion).pasosVistos;
      botones.forEach(function (b, i) { b.classList.toggle('visto', vistos.indexOf(i) >= 0); });
    }

    function ir(i) {
      actual = Math.max(0, Math.min(pasos.length - 1, i));
      var paso = pasos[actual];
      numero.textContent = (actual + 1) + '/' + pasos.length;
      titulo.textContent = paso.titulo;
      cuerpo.innerHTML = paso.html;
      ant.disabled = actual === 0;
      sig.disabled = actual === pasos.length - 1;
      botones.forEach(function (b, j) {
        if (j === actual) b.setAttribute('aria-current', 'step'); else b.removeAttribute('aria-current');
      });
      if (dib) dib.marcar(paso.activos);
      progreso.actualizar(opciones.sesion, function (p) {
        if (p.pasosVistos.indexOf(actual) < 0) p.pasosVistos.push(actual);
      });
      marcarVistos();
      if (opciones.alMostrar) opciones.alMostrar(actual, paso);
    }

    ant.addEventListener('click', function () { ir(actual - 1); });
    sig.addEventListener('click', function () { ir(actual + 1); });
    raiz.addEventListener('keydown', function (e) {
      if (e.target.closest('select, input, textarea')) return;
      if (e.key === 'ArrowRight') { ir(actual + 1); e.preventDefault(); }
      if (e.key === 'ArrowLeft') { ir(actual - 1); e.preventDefault(); }
    });
    ir(0);
    return { ir: ir };
  }

  // ---------- Mini-quiz con retroalimentación inmediata ----------
  // preguntas: [{ texto, opciones: [..], correcta: idx, explicacion }]
  function quiz(raiz, opciones) {
    var preguntas = opciones.preguntas;
    var marcador = raiz.querySelector('[data-quiz-puntaje]');
    var lista = raiz.querySelector('[data-quiz-preguntas]');
    var reiniciar = raiz.querySelector('[data-quiz-reiniciar]');
    var respuestas = {};

    function puntaje() {
      var c = 0, r = 0;
      Object.keys(respuestas).forEach(function (k) { r++; if (respuestas[k]) c++; });
      marcador.textContent = 'Respondiste ' + r + ' de ' + preguntas.length + ' · Correctas: ' + c;
      if (r === preguntas.length) {
        progreso.actualizar(opciones.sesion, function (p) {
          if (!p.quiz || c >= p.quiz.correctas) p.quiz = { correctas: c, total: preguntas.length };
        });
        marcador.textContent += c === preguntas.length ? ' · ¡Excelente! 🎉' : ' · Revisa las explicaciones y vuelve a intentarlo.';
      }
    }

    function dibujar() {
      lista.innerHTML = '';
      respuestas = {};
      preguntas.forEach(function (q, i) {
        var retro = el('div', { class: 'retro', 'aria-live': 'polite' });
        var alternativas = el('div', { class: 'alternativas', role: 'group', 'aria-labelledby': 'q' + i });
        q.opciones.forEach(function (texto, j) {
          var b = el('button', { type: 'button', html: texto });
          b.addEventListener('click', function () {
            var ok = j === q.correcta;
            respuestas[i] = ok;
            Array.prototype.forEach.call(alternativas.children, function (x, k) {
              x.disabled = true;
              if (k === q.correcta) x.classList.add('correcta');
            });
            if (!ok) b.classList.add('incorrecta');
            retro.innerHTML = (ok ? '✅ <strong>Correcto.</strong> ' : '❌ <strong>No exactamente.</strong> ') + q.explicacion;
            puntaje();
          });
          alternativas.appendChild(b);
        });
        lista.appendChild(el('div', { class: 'pregunta' }, [
          el('p', { id: 'q' + i, html: (i + 1) + '. ' + q.texto }), alternativas, retro
        ]));
      });
      puntaje();
    }

    if (reiniciar) reiniciar.addEventListener('click', dibujar);
    dibujar();
  }

  // ---------- Navegación entre sesiones ----------
  function navegacion(numero) {
    var C = window.CURSO;
    if (!C) return;
    var s = C.sesiones.filter(function (x) { return x.numero === numero; })[0];
    document.querySelectorAll('[data-enlace="guia"]').forEach(function (a) { a.href = C.urlPages + s.guia; });
    document.querySelectorAll('[data-enlace="rama"]').forEach(function (a) {
      if (s.rama) a.href = C.urlCodigo + '/tree/' + s.rama; else a.remove();
    });
    document.querySelectorAll('[data-dato="fecha"]').forEach(function (x) { x.textContent = s.fecha; });
    var nav = document.querySelector('[data-nav-sesiones]');
    if (!nav) return;
    function enlace(otra, clase, flecha) {
      if (!otra) return el('span');
      var texto = flecha === '←' ? '← S' + otra.numero + ': ' + otra.tema : 'S' + otra.numero + ': ' + otra.tema + ' →';
      return el('a', { class: 'boton ' + clase, href: '../s' + nn(otra.numero) + '/index.html', texto: texto });
    }
    var prev = C.sesiones.filter(function (x) { return x.numero === numero - 1; })[0];
    var next = C.sesiones.filter(function (x) { return x.numero === numero + 1; })[0];
    nav.appendChild(enlace(prev, 'anterior', '←'));
    nav.appendChild(enlace(next, 'siguiente', '→'));
  }

  window.Curso = {
    almacen: almacen, progreso: progreso, recorrido: recorrido, quiz: quiz, diagrama: diagrama,
    navegacion: navegacion, el: el, escapar: escapar, soles: soles, nn: nn, iniciarTema: iniciarTema
  };

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', iniciarTema);
  else iniciarTema();
})();
