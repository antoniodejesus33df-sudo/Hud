# HudForge

Mod cliente para **Minecraft 1.21.4 (Fabric)** con HUD totalmente personalizable y optimizado. Funciona en PC y en Android con Zalith Launcher.

## Qué personaliza (todo con estilos, colores, opacidad)
| Elemento | Estilos | Movible/escalable |
|---|---|---|
| Hotbar | 6: Oscuro, Minimal, Redondeado, Neón, Cristal, Separado | Sí |
| Inventario | 6: Oscuro, Cristal, Neón, Minimal, Claro, Redondeado | No (solo estilo) |
| Barra rápida (bajo el inventario) | 6: Continua, Neón, Cristal, Píldoras, Subrayado, Pixel | No (solo estilo) |
| Mira | 8: Cruz, Punto, Círculo, Cuadrado, T, Diamante, Cruz+Punto, Esquinas | Sí |
| Efectos (reemplaza el vanilla, con tiempo) | 5: Compacto, Detallado, Barra, Horizontal, Texto | Sí |
| Vida/hambre/armadura | — | Sí |

Extras: mira dinámica (reacciona a la recarga de ataque), parpadeo cuando un efecto está por acabar, efectos dañinos en rojo, números en slots vacíos, mano secundaria.

## Uso
- Tecla **Shift derecho** (configurable en Controles → HudForge) o el comando `/hudforge`.
- `/hudforge edit` abre directo el modo mover: arrastra, rueda = escala, flechas = ajuste fino (Shift = 10 px).
- La config se guarda en `config/hudforge.json`.

## Compilar
- PC: `gradle build` (Java 21) → `build/libs/hudforge-1.0.0.jar`.
- Sin PC: sube el proyecto a GitHub; el workflow `.github/workflows/build.yml` compila y deja el `.jar` en *Actions → Artifacts*.

## Optimización
Solo rectángulos (sin texturas ni nine-patch), cero asignaciones por frame en el camino caliente, formas de mira en caché, textos de tiempo en caché, y nada se dibuja si el elemento está desactivado (se usa el vanilla).

## Nota
El código se escribió contra los mappings Yarn 1.21.4+build.8 y no se pudo compilar en el entorno donde se generó. Si algún mixin falla al cargar, revisa el nombre/firma del método en `InGameHudMixin` / `InventoryScreenMixin`.
