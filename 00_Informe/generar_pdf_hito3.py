"""Renderiza el informe académico editable de Pliego como PDF A4."""
from pathlib import Path
import re
from xml.sax.saxutils import escape
from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Image, Paragraph, SimpleDocTemplate, Spacer

BASE = Path(__file__).resolve().parent
FUENTE = BASE / "Informe_Final_Hito3.md"
SALIDA = BASE / "Informe_Final_Hito3.pdf"
VERDE = colors.HexColor("#155746")
TINTA = colors.HexColor("#172d28")
MUTED = colors.HexColor("#52615b")


def tipografia():
    fonts = Path("C:/Windows/Fonts")
    if all((fonts / f).is_file() for f in ("arial.ttf", "arialbd.ttf")):
        pdfmetrics.registerFont(TTFont("Informe", str(fonts / "arial.ttf")))
        pdfmetrics.registerFont(TTFont("InformeBold", str(fonts / "arialbd.ttf")))
        return "Informe", "InformeBold"
    return "Helvetica", "Helvetica-Bold"


def pagina(canvas, doc):
    ancho, alto = A4
    canvas.setStrokeColor(colors.HexColor("#dce3dc"))
    canvas.line(52, 49, ancho - 52, 49)
    canvas.setFont("Helvetica", 9)
    canvas.setFillColor(MUTED)
    canvas.drawString(52, 34, "UNSA · Calidad de Software · Pliego 1.0.0")
    canvas.drawRightString(ancho - 52, 34, str(doc.page))
    canvas.setFont("Helvetica-Bold", 9)
    canvas.setFillColor(VERDE)
    canvas.drawString(52, alto - 37, "TRABAJO FINAL INTEGRADOR")


def formatear(texto):
    texto = escape(texto)
    texto = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", texto)
    return texto.replace("`", "")


def main():
    normal, bold = tipografia()
    pdfmetrics.registerFontFamily(normal, normal=normal, bold=bold, italic=normal, boldItalic=bold)
    estilos = {
        0: ParagraphStyle("Cuerpo", fontName=normal, fontSize=10.5, leading=15, textColor=TINTA, spaceAfter=6, alignment=TA_LEFT),
        1: ParagraphStyle("Titulo", fontName=bold, fontSize=29, leading=32, textColor=VERDE, spaceAfter=13, keepWithNext=True),
        2: ParagraphStyle("Seccion", fontName=bold, fontSize=15, leading=19, textColor=VERDE, spaceBefore=12, spaceAfter=6, keepWithNext=True),
        3: ParagraphStyle("Subseccion", fontName=bold, fontSize=11, leading=14, textColor=TINTA, spaceBefore=7, spaceAfter=4, keepWithNext=True),
        4: ParagraphStyle("Lista", fontName=normal, fontSize=10, leading=14, textColor=TINTA, leftIndent=12, spaceAfter=4),
    }
    elementos = []
    for linea in FUENTE.read_text(encoding="utf-8").splitlines():
        if not linea:
            continue
        if linea.startswith("!["):
            enlace = linea.split("](", 1)[1].rstrip(")")
            figura = Image(str(BASE / enlace))
            ratio = figura.imageHeight / figura.imageWidth
            figura.drawWidth = min(400, 220 / ratio)
            figura.drawHeight = figura.drawWidth * ratio
            elementos.extend([Spacer(1, 6), figura, Spacer(1, 7)])
        elif (cabecera := re.match(r"^(#{1,3}) (.*)", linea)):
            elementos.append(Paragraph(formatear(cabecera.group(2)), estilos[len(cabecera.group(1))]))
        elif linea.startswith("- "):
            elementos.append(Paragraph(formatear(linea[2:]), estilos[4], bulletText="•"))
        else:
            elementos.append(Paragraph(formatear(linea), estilos[0]))
    documento = SimpleDocTemplate(str(SALIDA), pagesize=A4, title="Informe final de Pliego",
                                 leftMargin=52, rightMargin=52, topMargin=65, bottomMargin=65)
    documento.build(elementos, onFirstPage=pagina, onLaterPages=pagina)


if __name__ == "__main__":
    main()
