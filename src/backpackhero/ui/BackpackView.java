package backpackhero.ui;

import java.awt.*;
import backpackhero.model.*;
import backpackhero.model.item.Item;

final class BackpackView {
  // taille "carrée" par cellule
  float computeCellSize(float W, float H, int cols, int rows) {
    float margin = 40f;
    float gridW = W - 2 * margin;
    float gridH = H - 2 * margin;
    float cellW = gridW / cols;
    float cellH = gridH / rows;
    return Math.min(cellW, cellH);
  }

  // centre la grille
  Point computeOrigin(float W, float H, int cols, int rows, float cell) {
    float gridW = cols * cell;
    float gridH = rows * cell;
    int ox = Math.round((W - gridW) / 2f);
    int oy = Math.round((H - gridH) / 2f);
    return new Point(ox, oy);
  }

  void drawGrid(Graphics2D g, Point origin, float cell, Backpack bp) {
    int rows = bp.maxRows();
    int cols = bp.maxCols();
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        int x = Math.round(origin.x + c * cell);
        int y = Math.round(origin.y + r * cell);

        // case active/inactive
        if (bp.isActiveCell(r, c)) {
          g.setColor(new Color(64, 80, 64));      // fond actif
          g.fillRect(x, y, Math.round(cell), Math.round(cell));
          g.setColor(new Color(140, 200, 140));   // bord actif
        } else {
          g.setColor(new Color(40, 40, 40));      // fond inactif
          g.fillRect(x, y, Math.round(cell), Math.round(cell));
          g.setColor(new Color(90, 90, 90));      // bord inactif
        }
        g.drawRect(x, y, Math.round(cell), Math.round(cell));
      }
    }
  }

  void drawItems(Graphics2D g, Point origin, float cell, Backpack bp) {
    g.setStroke(new BasicStroke(2f));

    for (var eq : bp.getEquipments()) {
      Position topLeft = bp.getPosition(eq);
      if (topLeft == null) continue;

      int r = topLeft.row();
      int c = topLeft.col();
      var shape = eq.getCurrentShape();
      var occ = shape.getOccupiedPositions();

      // couleur suivant type
      Color fill = colorFor(eq.item());
      g.setColor(fill);
      for (var pos : occ) {
        int rr = r + pos.row();
        int cc = c + pos.col();
        int x = Math.round(origin.x + cc * cell);
        int y = Math.round(origin.y + rr * cell);
        g.fillRect(x, y, Math.round(cell), Math.round(cell));
      }

      // bord item
      g.setColor(Color.BLACK);
      for (var pos : occ) {
        int rr = r + pos.row();
        int cc = c + pos.col();
        int x = Math.round(origin.x + cc * cell);
        int y = Math.round(origin.y + rr * cell);
        g.drawRect(x, y, Math.round(cell), Math.round(cell));
      }

      // nom
      g.setColor(Color.WHITE);
      g.drawString(eq.item().getName(), Math.round(origin.x + c * cell + 4), Math.round(origin.y + r * cell + 14));
    }
  }

  // map très simple item -> couleur
  private Color colorFor(Item item) {
    String name = item.getClass().getSimpleName();
    return switch (name) {
      case "Sword"     -> new Color(200, 80, 80);
      case "Shield"    -> new Color(80, 120, 200);
      case "Armor"     -> new Color(120, 120, 120);
      case "ManaStone" -> new Color(120, 60, 180);
      case "Gold"      -> new Color(200, 170, 40);
      case "Hatchet"   -> new Color(210, 110, 60);
      case "Curse"     -> new Color(120, 20, 20);
      default          -> new Color(100, 100, 140);
    };
  }

  /** Convertit un clic pixel -> (row,col) de la grille, ou null si hors-grille. */
  int[] pixelToCell(float px, float py, Point origin, float cell, int cols, int rows) {
    int col = (int)Math.floor((px - origin.x) / cell);
    int row = (int)Math.floor((py - origin.y) / cell);
    if (col < 0 || col >= cols || row < 0 || row >= rows) {
      return null;
    }
    return new int[]{row, col};
  }
}
