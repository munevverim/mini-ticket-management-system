import type { Cell, Row, Worksheet } from "exceljs";
import type { PerformanceReport, TicketReport, WorkloadReport } from "./report-api";

const NAVY = "0B1F3A";
const BLUE = "2563EB";
const LIGHT_BLUE = "EAF2FF";
const WHITE = "FFFFFF";
const SLATE = "475569";
const LIGHT_SLATE = "F1F5F9";
const GREEN = "059669";
const AMBER = "D97706";
const RED = "DC2626";

const statusLabels: Record<string, string> = { OPEN: "Açık", IN_PROGRESS: "İşlemde", RESOLVED: "Çözüldü", CLOSED: "Kapalı" };
const priorityLabels: Record<string, string> = { LOW: "Düşük", MEDIUM: "Orta", HIGH: "Yüksek", CRITICAL: "Kritik" };
const agingLabels: Record<string, string> = { "0_1_DAYS": "0–1 gün", "2_3_DAYS": "2–3 gün", "4_7_DAYS": "4–7 gün", OVER_7_DAYS: "7+ gün" };

function title(sheet: Worksheet, text: string, subtitle: string, lastColumn: string) {
  sheet.mergeCells(`A1:${lastColumn}1`);
  const heading = sheet.getCell("A1");
  heading.value = text;
  heading.font = { name: "Aptos Display", size: 22, bold: true, color: { argb: WHITE } };
  heading.fill = { type: "pattern", pattern: "solid", fgColor: { argb: NAVY } };
  heading.alignment = { vertical: "middle", horizontal: "left" };
  sheet.getRow(1).height = 42;

  sheet.mergeCells(`A2:${lastColumn}2`);
  const description = sheet.getCell("A2");
  description.value = subtitle;
  description.font = { name: "Aptos", size: 10, color: { argb: SLATE } };
  description.fill = { type: "pattern", pattern: "solid", fgColor: { argb: LIGHT_BLUE } };
  description.alignment = { vertical: "middle" };
  sheet.getRow(2).height = 25;
  sheet.views = [{ state: "frozen", ySplit: 2 }];
}

function section(row: Row, text: string, lastColumn: number) {
  row.getCell(1).value = text;
  row.getCell(1).font = { bold: true, size: 12, color: { argb: WHITE } };
  row.getCell(1).fill = { type: "pattern", pattern: "solid", fgColor: { argb: BLUE } };
  row.getCell(1).alignment = { vertical: "middle" };
  row.worksheet.mergeCells(row.number, 1, row.number, lastColumn);
  row.height = 24;
}

function header(row: Row) {
  row.eachCell(cell => {
    cell.font = { bold: true, color: { argb: WHITE } };
    cell.fill = { type: "pattern", pattern: "solid", fgColor: { argb: NAVY } };
    cell.alignment = { vertical: "middle", horizontal: "center" };
    cell.border = { bottom: { style: "thin", color: { argb: BLUE } } };
  });
  row.height = 23;
}

function stripe(row: Row, index: number) {
  if (index % 2 === 0) row.eachCell(cell => { cell.fill = { type: "pattern", pattern: "solid", fgColor: { argb: LIGHT_SLATE } }; });
  row.eachCell(cell => { cell.alignment = { vertical: "middle" }; });
  row.height = 21;
}

function percentBar(cell: Cell, percentage: number) {
  cell.value = percentage / 100;
  cell.numFmt = "0.0%";
}

export async function exportFullReport(report: TicketReport, workloadReport: WorkloadReport, performanceReport: PerformanceReport, assigneeName?: string) {
  const ExcelJS = (await import("exceljs")).default;
  const workbook = new ExcelJS.Workbook();
  workbook.creator = "TicketFlow";
  workbook.company = "TicketFlow";
  workbook.created = new Date();
  workbook.subject = "Ticket operasyon raporu";

  const summary = workbook.addWorksheet("Yönetici Özeti", { properties: { tabColor: { argb: BLUE } } });
  summary.columns = [{ width: 27 }, { width: 18 }, { width: 27 }, { width: 18 }, { width: 27 }, { width: 18 }];
  title(summary, "TICKETFLOW · OPERASYON RAPORU", `${report.from} – ${report.to}  |  Sorumlu: ${assigneeName ?? "Tüm kullanıcılar"}  |  Oluşturulma: ${new Intl.DateTimeFormat("tr-TR", { dateStyle: "medium", timeStyle: "short" }).format(new Date())}`, "F");
  section(summary.getRow(4), "Yönetici Özeti", 6);

  const metrics: [string, string | number, string][] = [
    ["Toplam Ticket", report.summary.total, BLUE], ["Kapanma Oranı", report.summary.closureRate / 100, GREEN],
    ["Ortalama Çözüm (Saat)", report.summary.averageResolutionHours ?? "—", BLUE], ["Atanmamış", report.summary.unassigned, AMBER],
    ["Yüksek / Kritik", report.summary.highPriority, RED], ["Kapalı", report.summary.closed, GREEN],
  ];
  metrics.forEach(([label, value, color], index) => {
    const pair = index % 3;
    const row = 6 + Math.floor(index / 3) * 3;
    const labelCell = summary.getCell(row, pair * 2 + 1);
    const valueCell = summary.getCell(row, pair * 2 + 2);
    labelCell.value = label; valueCell.value = value;
    labelCell.font = { bold: true, color: { argb: SLATE } };
    valueCell.font = { bold: true, size: 18, color: { argb: color } };
    for (const cell of [labelCell, valueCell]) {
      cell.fill = { type: "pattern", pattern: "solid", fgColor: { argb: LIGHT_SLATE } };
      cell.alignment = { vertical: "middle" };
    }
    if (label === "Kapanma Oranı") valueCell.numFmt = "0.0%";
    summary.getRow(row).height = 25; summary.getRow(row + 1).height = 29;
  });

  section(summary.getRow(13), "Durum Dağılımı", 3);
  const statusHeader = summary.getRow(14); statusHeader.values = ["Durum", "Ticket Sayısı", "Oran"]; header(statusHeader);
  report.byStatus.forEach((item, index) => { const row = summary.getRow(15 + index); row.values = [statusLabels[item.key], item.count, item.percentage / 100]; row.getCell(3).numFmt = "0.0%"; stripe(row, index); });

  section(summary.getRow(21), "Öncelik Dağılımı", 3);
  const priorityHeader = summary.getRow(22); priorityHeader.values = ["Öncelik", "Ticket Sayısı", "Oran"]; header(priorityHeader);
  report.byPriority.forEach((item, index) => { const row = summary.getRow(23 + index); row.values = [priorityLabels[item.key], item.count, item.percentage / 100]; row.getCell(3).numFmt = "0.0%"; stripe(row, index); });

  section(summary.getRow(29), "Açık Ticket Yaşlandırması", 2);
  const agingHeader = summary.getRow(30); agingHeader.values = ["Yaş Aralığı", "Ticket Sayısı"]; header(agingHeader);
  Object.keys(agingLabels).forEach((key, index) => { const item = report.aging.find(value => value.key === key); const row = summary.getRow(31 + index); row.values = [agingLabels[key], item?.count ?? 0]; stripe(row, index); });

  const trend = workbook.addWorksheet("Günlük Trend", { properties: { tabColor: { argb: GREEN } } });
  trend.columns = [{ width: 18 }, { width: 18 }, { width: 18 }, { width: 20 }];
  title(trend, "GÜNLÜK TICKET TRENDİ", "Seçili dönemde açılan ve kapanan ticket hareketi", "D");
  const trendHeader = trend.getRow(4); trendHeader.values = ["Tarih", "Açılan", "Kapanan", "Net Değişim"]; header(trendHeader);
  report.dailyTrend.forEach((item, index) => { const row = trend.getRow(5 + index); row.values = [item.date, item.created, item.closed, item.created - item.closed]; stripe(row, index); });
  trend.autoFilter = { from: "A4", to: `D${Math.max(4, report.dailyTrend.length + 4)}` };

  const workload = workbook.addWorksheet("Kişi İş Yükü", { properties: { tabColor: { argb: AMBER } } });
  workload.columns = [{ width: 28 }, { width: 14 }, { width: 14 }, { width: 14 }, { width: 14 }, { width: 14 }, { width: 16 }, { width: 16 }, { width: 16 }];
  title(workload, "KİŞİ İŞ YÜKÜ", "Şu an üzerlerinde açık olan ticket'lar ve seçili dönemdeki atama hareketi", "I");
  const workloadHeader = workload.getRow(4);
  workloadHeader.values = ["Kullanıcı", "Şu An Toplam", "Açık", "İşlemde", "Çözüldü", "Kapalı", "Dönemde Atanan", "Dönemde Kapanan", "Ort. Elde Tutma (Saat)"];
  header(workloadHeader);
  workloadReport.workload.forEach((item, index) => {
    const row = workload.getRow(5 + index);
    row.values = [item.name, item.currentTotal, item.currentOpen, item.currentInProgress, item.currentResolved, item.currentClosed,
      item.assignedInRange, item.closedInRange, item.avgAssignmentHours ?? "—"];
    stripe(row, index);
  });
  workload.autoFilter = { from: "A4", to: `I${Math.max(4, workloadReport.workload.length + 4)}` };

  const performance = workbook.addWorksheet("Kişi Performansı", { properties: { tabColor: { argb: GREEN } } });
  performance.columns = [{ width: 28 }, { width: 16 }, { width: 18 }, { width: 14 }, { width: 14 }, { width: 18 }, { width: 14 }];
  title(performance, "KİŞİ PERFORMANSI", "İlk yanıtı ve çözümü kimin verdiğine göre SLA performansı", "G");
  const performanceHeader = performance.getRow(4);
  performanceHeader.values = ["Kullanıcı", "Yanıt Verilen", "Ort. Yanıt Süresi (Saat)", "Yanıt SLA", "Çözülen", "Ort. Çözüm Süresi (Saat)", "Çözüm SLA"];
  header(performanceHeader);
  performanceReport.performance.forEach((item, index) => {
    const row = performance.getRow(5 + index);
    row.values = [item.name, item.responsesGiven, item.avgResponseHours ?? "—", 0, item.resolutionsGiven, item.avgResolutionHours ?? "—", 0];
    percentBar(row.getCell(4), item.responseMetRate);
    percentBar(row.getCell(7), item.resolutionMetRate);
    stripe(row, index);
  });
  performance.autoFilter = { from: "A4", to: `G${Math.max(4, performanceReport.performance.length + 4)}` };

  const oldest = workbook.addWorksheet("Aksiyon Bekleyenler", { properties: { tabColor: { argb: RED } } });
  oldest.columns = [{ width: 12 }, { width: 42 }, { width: 16 }, { width: 16 }, { width: 25 }, { width: 16 }, { width: 14 }];
  title(oldest, "AKSİYON BEKLEYEN TICKET'LAR", "En uzun süredir açık olan ticket'lar", "G");
  const oldestHeader = oldest.getRow(4); oldestHeader.values = ["Ticket", "Başlık", "Öncelik", "Durum", "Atanan", "Oluşturma", "Yaş (Gün)"]; header(oldestHeader);
  report.oldestOpenTickets.forEach((item, index) => {
    const row = oldest.getRow(5 + index); row.values = [`TAL-${item.id}`, item.title, priorityLabels[item.priority], statusLabels[item.status], item.assigneeName ?? "Atanmamış", new Date(item.createdAt), item.ageDays];
    row.getCell(6).numFmt = "dd.mm.yyyy"; stripe(row, index);
    if (item.ageDays > 7) row.getCell(7).font = { bold: true, color: { argb: RED } };
    if (item.priority === "CRITICAL") row.getCell(3).font = { bold: true, color: { argb: RED } };
  });
  oldest.autoFilter = { from: "A4", to: `G${Math.max(4, report.oldestOpenTickets.length + 4)}` };

  for (const sheet of workbook.worksheets) {
    sheet.pageSetup = { orientation: "landscape", fitToPage: true, fitToWidth: 1, fitToHeight: 0, margins: { left: 0.25, right: 0.25, top: 0.5, bottom: 0.5, header: 0.2, footer: 0.2 } };
    sheet.headerFooter.oddFooter = "&LTicketFlow Kurumsal Rapor&C&Gizli&R&P / &N";
  }

  const buffer = await workbook.xlsx.writeBuffer();
  const bytes = new Uint8Array(buffer);
  const url = URL.createObjectURL(new Blob([bytes], { type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" }));
  const anchor = document.createElement("a");
  anchor.href = url; anchor.download = `TicketFlow-Kurumsal-Rapor-${report.from}-${report.to}.xlsx`; anchor.click();
  URL.revokeObjectURL(url);
}
