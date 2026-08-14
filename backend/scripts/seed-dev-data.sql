BEGIN;

UPDATE users SET role = 'ADMIN', updated_at = NOW()
WHERE email = 'admin@ticket.local';

UPDATE users SET role = 'MANAGER', updated_at = NOW()
WHERE email IN ('manager@ticket.local', 'support@ticket.local');

WITH seed(title, description, status, priority, creator_email, assignee_email, age) AS (
    VALUES
      ('E-posta sunucusuna erişim sorunu', 'Kullanıcılar e-posta hesaplarını senkronize edemiyor. Sunucu bağlantılarının incelenmesi gerekiyor.', 'OPEN', 'HIGH', 'ayse@ticket.local', 'support@ticket.local', INTERVAL '2 hours'),
      ('VPN bağlantısı sürekli kopuyor', 'Uzaktan çalışan ekip VPN bağlantısında aralıklı kopmalar yaşıyor.', 'IN_PROGRESS', 'CRITICAL', 'mehmet@ticket.local', 'support@ticket.local', INTERVAL '1 day'),
      ('Yeni kullanıcı hesabı talebi', 'Finans ekibine katılan personel için uygulama hesaplarının açılması gerekiyor.', 'RESOLVED', 'MEDIUM', 'ayse@ticket.local', 'manager@ticket.local', INTERVAL '2 days'),
      ('Yazıcı toner uyarısı', 'Üçüncü kattaki renkli yazıcı toner değişimi uyarısı veriyor.', 'CLOSED', 'LOW', 'mehmet@ticket.local', 'support@ticket.local', INTERVAL '4 days'),
      ('CRM raporu açılmıyor', 'Aylık satış raporu seçildiğinde uygulama boş ekran gösteriyor.', 'OPEN', 'HIGH', 'manager@ticket.local', NULL, INTERVAL '5 hours'),
      ('Dizüstü bilgisayar performans sorunu', 'Bilgisayar açılış sırasında ve toplantı uygulamalarında çok yavaş çalışıyor.', 'IN_PROGRESS', 'MEDIUM', 'ayse@ticket.local', 'support@ticket.local', INTERVAL '3 days'),
      ('Dosya sunucusu yetki talebi', 'Proje arşivi klasörü için salt okunur erişim yetkisi gerekiyor.', 'OPEN', 'LOW', 'mehmet@ticket.local', 'manager@ticket.local', INTERVAL '6 hours'),
      ('Üretim uygulamasında 500 hatası', 'Sipariş kaydetme işleminde bazı kullanıcılarda sunucu hatası alınıyor.', 'IN_PROGRESS', 'CRITICAL', 'manager@ticket.local', 'admin@ticket.local', INTERVAL '30 minutes'),
      ('Toplantı odası ekranı çalışmıyor', 'Büyük toplantı odasındaki ekran HDMI sinyali algılamıyor.', 'RESOLVED', 'MEDIUM', 'mehmet@ticket.local', 'support@ticket.local', INTERVAL '6 days'),
      ('Parola sıfırlama talebi', 'Kurumsal portal parolası unutuldu ve hesap kilitlendi.', 'CLOSED', 'LOW', 'ayse@ticket.local', 'manager@ticket.local', INTERVAL '8 days'),
      ('Yedekleme kontrolü', 'Gece çalışan veritabanı yedekleme görevinin sonucu kontrol edilmeli.', 'OPEN', 'HIGH', 'admin@ticket.local', 'support@ticket.local', INTERVAL '10 hours'),
      ('Mobil uygulama bildirimleri gelmiyor', 'Android cihazlarda yeni ticket bildirimleri görüntülenmiyor.', 'OPEN', 'MEDIUM', 'mehmet@ticket.local', NULL, INTERVAL '12 hours')
)
INSERT INTO tickets(title, description, status, priority, created_by, assigned_to, created_at, updated_at, version)
SELECT s.title, s.description, s.status, s.priority, creator.id, assignee.id,
       NOW() - s.age, NOW() - s.age, 0
FROM seed s
JOIN users creator ON creator.email = s.creator_email
LEFT JOIN users assignee ON assignee.email = s.assignee_email
WHERE NOT EXISTS (SELECT 1 FROM tickets t WHERE t.title = s.title);

WITH seed(ticket_title, author_email, message, age) AS (
    VALUES
      ('E-posta sunucusuna erişim sorunu', 'support@ticket.local', 'Sunucu loglarını ve bağlantı havuzunu kontrol etmeye başladım.', INTERVAL '90 minutes'),
      ('E-posta sunucusuna erişim sorunu', 'ayse@ticket.local', 'Sorun masaüstü ve mobil istemcilerde aynı şekilde devam ediyor.', INTERVAL '60 minutes'),
      ('VPN bağlantısı sürekli kopuyor', 'support@ticket.local', 'Ağ geçidi metriklerinde paket kaybı tespit edildi.', INTERVAL '20 hours'),
      ('Üretim uygulamasında 500 hatası', 'admin@ticket.local', 'İlgili istek için uygulama logları toplandı, kök neden analizi sürüyor.', INTERVAL '20 minutes'),
      ('Dosya sunucusu yetki talebi', 'manager@ticket.local', 'Yetki kapsamı proje klasörüyle sınırlandırılacak.', INTERVAL '4 hours')
)
INSERT INTO comments(ticket_id, user_id, message, created_at)
SELECT ticket.id, author.id, s.message, NOW() - s.age
FROM seed s
JOIN tickets ticket ON ticket.title = s.ticket_title
JOIN users author ON author.email = s.author_email
WHERE NOT EXISTS (
    SELECT 1 FROM comments c WHERE c.ticket_id = ticket.id AND c.message = s.message
);

COMMIT;
