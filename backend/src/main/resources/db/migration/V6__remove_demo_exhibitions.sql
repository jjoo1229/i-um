update artwork
set exhibition_id = 'nmok-permanent'
where exhibition_id in ('impressionism-2024', 'national-museum-collection');

delete from exhibition
where id in ('impressionism-2024', 'national-museum-collection');
