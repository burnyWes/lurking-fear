package lurkingfear.game.infrastructure.page;

import java.util.Optional;
import lurkingfear.game.domain.MapPicture;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Tile;
import lurkingfear.game.domain.WallLine;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.canvas.CanvasRenderingContext2D;
import org.teavm.jso.dom.html.HTMLCanvasElement;

final class MapCanvas {

  private static final int BLINK_MILLIS = 500;
  private static final double WALL_SHARE_OF_TILE = 0.06;
  private static final double OBSTACLE_MARGIN_SHARE_OF_TILE = 0.15;
  private static final double THINNEST_WALL_PIXELS = 2;
  private static final double OUTLINE_SHARE_OF_TILE = 0.03;
  private static final double THINNEST_OUTLINE_PIXELS = 1;
  private static final double ARROW_LENGTH_TILES = 0.7;
  private static final double ARROW_WIDTH_TILES = 0.5;
  private static final double NOTCH_SHARE_OF_LENGTH = 0.4;
  private static final int NOT_BLINKING = -1;

  private final HTMLCanvasElement canvas;
  private Optional<MapPicture> shown = Optional.empty();
  private int blinkTimer = NOT_BLINKING;
  private boolean exitLit = true;

  MapCanvas(HTMLCanvasElement canvas) {
    this.canvas = canvas;
    Window.current().addEventListener("resize", event -> shown.ifPresent(this::draw));
  }

  void show(MapPicture picture) {
    shown = Optional.of(picture);
    if (blinkTimer == NOT_BLINKING) {
      exitLit = true;
      blinkTimer = Window.setInterval(this::blink, BLINK_MILLIS);
    }
    draw(picture);
  }

  void hide() {
    shown = Optional.empty();
    if (blinkTimer != NOT_BLINKING) {
      Window.clearInterval(blinkTimer);
      blinkTimer = NOT_BLINKING;
    }
  }

  private void blink() {
    exitLit = !exitLit;
    shown.ifPresent(this::draw);
  }

  private void draw(MapPicture picture) {
    double pixelRatio = Window.current().getDevicePixelRatio();
    int width = (int) Math.round(canvas.getClientWidth() * pixelRatio);
    int height = (int) Math.round(canvas.getClientHeight() * pixelRatio);
    if (width <= 0 || height <= 0) {
      return;
    }
    if (canvas.getWidth() != width || canvas.getHeight() != height) {
      canvas.setWidth(width);
      canvas.setHeight(height);
    }
    CanvasRenderingContext2D context = (CanvasRenderingContext2D) canvas.getContext("2d");
    Projection projection = new Projection(picture, width, height);
    context.setFillStyle(colorOf("--surface"));
    context.fillRect(0, 0, width, height);
    drawFloor(context, picture, projection);
    drawFindAreas(context, picture, projection);
    drawObstacles(context, picture, projection);
    drawExit(context, picture, projection);
    drawGoal(context, picture, projection);
    drawWalls(context, picture, projection);
    drawPlayer(context, picture, projection);
  }

  private static void drawFloor(
      CanvasRenderingContext2D context, MapPicture picture, Projection projection) {
    context.setFillStyle(colorOf("--map-floor"));
    picture.floor().forEach(tile -> fillTile(context, tile, projection));
    picture.obstacles().forEach(tile -> fillTile(context, tile, projection));
  }

  private static void drawFindAreas(
      CanvasRenderingContext2D context, MapPicture picture, Projection projection) {
    context.setFillStyle(colorOf("--map-find"));
    picture.findAreas().forEach(tile -> fillTile(context, tile, projection));
  }

  private static void drawObstacles(
      CanvasRenderingContext2D context, MapPicture picture, Projection projection) {
    context.setFillStyle(colorOf("--map-obstacle"));
    double margin = OBSTACLE_MARGIN_SHARE_OF_TILE * projection.pixelsPerTile();
    picture
        .obstacles()
        .forEach(tile -> {
          double left = Math.floor(projection.x(tile.column()) + margin);
          double right = Math.floor(projection.x(tile.column() + 1) - margin);
          double top = Math.floor(projection.y(tile.row() + 1) + margin);
          double bottom = Math.floor(projection.y(tile.row()) - margin);
          context.fillRect(left, top, right - left, bottom - top);
        });
  }

  private void drawExit(
      CanvasRenderingContext2D context, MapPicture picture, Projection projection) {
    picture
        .exit()
        .ifPresent(exit -> {
          context.setFillStyle(blinkingTargetColor());
          fillTile(context, exit, projection);
        });
  }

  private void drawGoal(
      CanvasRenderingContext2D context, MapPicture picture, Projection projection) {
    if (picture.goal().isEmpty()) {
      return;
    }
    context.setFillStyle(blinkingTargetColor());
    picture.goal().forEach(tile -> fillTile(context, tile, projection));
  }

  private String blinkingTargetColor() {
    boolean accent = exitLit || prefersReducedMotion();
    return colorOf(accent ? "--accent" : "--map-exit-blink");
  }

  private static void fillTile(CanvasRenderingContext2D context, Tile tile, Projection projection) {
    double left = Math.floor(projection.x(tile.column()));
    double right = Math.floor(projection.x(tile.column() + 1));
    double top = Math.floor(projection.y(tile.row() + 1));
    double bottom = Math.floor(projection.y(tile.row()));
    context.fillRect(left, top, right - left, bottom - top);
  }

  private static void drawWalls(
      CanvasRenderingContext2D context, MapPicture picture, Projection projection) {
    context.setStrokeStyle(colorOf("--map-wall"));
    context.setLineWidth(
        Math.max(THINNEST_WALL_PIXELS, WALL_SHARE_OF_TILE * projection.pixelsPerTile()));
    context.setLineCap("square");
    context.beginPath();
    for (WallLine line : picture.walls()) {
      context.moveTo(
          projection.x(line.from().rightMeters()), projection.y(line.from().aheadMeters()));
      context.lineTo(projection.x(line.to().rightMeters()), projection.y(line.to().aheadMeters()));
    }
    context.stroke();
  }

  private static void drawPlayer(
      CanvasRenderingContext2D context, MapPicture picture, Projection projection) {
    double halfLength = ARROW_LENGTH_TILES / 2;
    double halfWidth = ARROW_WIDTH_TILES / 2;
    double notch = -halfLength + NOTCH_SHARE_OF_LENGTH * ARROW_LENGTH_TILES;
    double[][] outline = {
      {0, halfLength}, {halfWidth, -halfLength}, {0, notch}, {-halfWidth, -halfLength}
    };
    double radians = picture.facing().radians();
    Position player = picture.player();
    context.beginPath();
    for (int corner = 0; corner < outline.length; corner++) {
      double across = outline[corner][0];
      double along = outline[corner][1];
      double rightward = across * Math.cos(radians) + along * Math.sin(radians);
      double ahead = -across * Math.sin(radians) + along * Math.cos(radians);
      double x = projection.x(player.rightMeters() + rightward);
      double y = projection.y(player.aheadMeters() + ahead);
      if (corner == 0) {
        context.moveTo(x, y);
      } else {
        context.lineTo(x, y);
      }
    }
    context.closePath();
    context.setFillStyle(colorOf("--map-player"));
    context.fill();
    context.setStrokeStyle(colorOf("--surface"));
    context.setLineWidth(
        Math.max(THINNEST_OUTLINE_PIXELS, OUTLINE_SHARE_OF_TILE * projection.pixelsPerTile()));
    context.setLineJoin("round");
    context.stroke();
  }

  private record Projection(MapPicture picture, double width, double height) {

    double pixelsPerTile() {
      return Math.min(width, height) / picture.view().tilesAcross();
    }

    double x(double rightMeters) {
      return width / 2 + (rightMeters - picture.view().center().rightMeters()) * pixelsPerTile();
    }

    double y(double aheadMeters) {
      return height / 2 - (aheadMeters - picture.view().center().aheadMeters()) * pixelsPerTile();
    }
  }

  @JSBody(
      params = {"name"},
      script = "return getComputedStyle(document.documentElement).getPropertyValue(name).trim();")
  private static native String colorOf(String name);

  @JSBody(script = "return window.matchMedia('(prefers-reduced-motion: reduce)').matches;")
  private static native boolean prefersReducedMotion();
}
