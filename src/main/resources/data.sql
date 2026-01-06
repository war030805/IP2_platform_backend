INSERT INTO games(id, name, description, image, status, price,reduced_price,  rating, max_players, min_players)
VALUES
    ('12db2244-9995-46e8-8ddb-32f692e7777c', 'Elden Quest',
     'Build castles make friends, fight enemies!',
     'https://www.historyhit.com/app/uploads/2021/10/Stronghold-750px.jpg',
     'AVAILABLE', 39.99, null,4, 10, 5),

    ('15ac7349-9995-46e8-8ddb-32f692e6666c', 'Star Arena',
     'Protect forts make friends, fight zombies!',
     'https://assetsio.gnwcdn.com/fort-board-game-layout.jpg?width=690&quality=85&format=jpg&dpr=1.5&auto=webp',
     'AVAILABLE', 24.99, null,3, 10, 5),

    ('13db2244-9995-46e8-8ddb-32f692e7777c', 'Cyber Legends',
     'Survive in the most futuristic city',
     'https://eu-images.contentstack.com/v3/assets/bltabaa95ef14172c61/blt04906700859246e0/672b24c1a6e7a862c7fba77d/future-ready-cities-promo.jpg',
     'AVAILABLE', 45.99, null,5, 10, 5),

    ('23aa1111-0001-46e8-8ddb-32f692e70001', 'Mystic Quest',
     'Explore a mystical world full of secrets',
     'https://images.stockcake.com/public/b/e/9/be9d8e2c-8ed5-42f7-851e-a12211e56529_large/enchanted-forest-scene-stockcake.jpg',
     'AVAILABLE', 45.99, null,4.5, 10, 5),

    ('23aa1111-0002-46e8-8ddb-32f692e70002', 'Racing Rivals',
     'Compete in high-speed neon street races',
     'https://c4.wallpaperflare.com/wallpaper/193/556/883/car-neon-chevrolet-corvette-race-cars-hd-wallpaper-preview.jpg',
     'AVAILABLE', 45.99, null,4.2, 10, 5),

    ('23aa1111-0003-46e8-8ddb-32f692e70003', 'Battle Arena',
     'Fight your way to the top in intense arena battles',
     'https://t3.ftcdn.net/jpg/05/88/22/84/360_F_588228457_koKzaFeEinbH01aFSQeS4NjPdHnebgVY.jpg',
     'AVAILABLE', 45.99, null,4.9, 10, 5),

    ('23aa1111-0004-46e8-8ddb-32f692e70004', 'Space Odyssey',
     'Embark on an interstellar role-playing adventure',
     'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSzBFidf0FuY7p9H9cOzYdn2LjMEF0LnudEhw&s',
     'AVAILABLE', 45.99, null,4.6, 10, 5),

    ('23aa1111-0005-46e8-8ddb-32f692e70005', 'Puzzle Master',
     'Challenge your mind with complex puzzles',
     'https://images5.alphacoders.com/372/372113.jpg',
     'AVAILABLE', 49.99,39.99,4.3, 10, 5);

INSERT INTO game_genres(game_id, genre) VALUES
                                            ('12db2244-9995-46e8-8ddb-32f692e7777c', 'STRATEGY'),
                                            ('12db2244-9995-46e8-8ddb-32f692e7777c', 'RPG'),

                                            ('15ac7349-9995-46e8-8ddb-32f692e6666c', 'SCIFI'),
                                            ('15ac7349-9995-46e8-8ddb-32f692e6666c', 'STRATEGY'),

                                            ('13db2244-9995-46e8-8ddb-32f692e7777c', 'ACTION'),
                                            ('13db2244-9995-46e8-8ddb-32f692e7777c', 'RPG'),

                                            ('23aa1111-0001-46e8-8ddb-32f692e70001', 'ADVENTURE'),
                                            ('23aa1111-0002-46e8-8ddb-32f692e70002', 'RACING'),
                                            ('23aa1111-0003-46e8-8ddb-32f692e70003', 'FIGHTING'),
                                            ('23aa1111-0004-46e8-8ddb-32f692e70004', 'SCIFI'),
                                            ('23aa1111-0004-46e8-8ddb-32f692e70004', 'RPG'),
                                            ('23aa1111-0005-46e8-8ddb-32f692e70005', 'PUZZLE');


INSERT INTO cosmetic_items (id, name, description, price, type, rarity, primary_color, secondary_color, image_url)
VALUES('11111111-1111-1111-1111-111111111111', 'adventurer Alex', 'A fun and adventurous profile icon.', 100, 'ICON', 'COMMON', NULL, NULL, 'https://api.dicebear.com/9.x/avataaars/svg?seed=Alex'),
      ('22222222-2222-2222-2222-222222222222', 'Cool Casey', 'A cool, laid-back avatar for your profile.', 150, 'ICON', 'RARE', NULL, NULL, 'https://api.dicebear.com/9.x/avataaars/svg?seed=Casey'),
      ('33333333-3333-3333-3333-333333333333', 'Happy Harper', 'A cheerful profile icon to brighten your day.', 200, 'ICON', 'EPIC', NULL, NULL, 'https://api.dicebear.com/9.x/avataaars/svg?seed=Harper'),
      ('44444444-4444-4444-4444-444444444444', 'Mystic Morgan', 'A mysterious and stylish avatar.', 300, 'ICON', 'RARE', NULL, NULL, 'https://api.dicebear.com/9.x/avataaars/svg?seed=Morgan'),
      ('55555555-5555-5555-5555-555555555555', 'Legendary Lee', 'A legendary icon for elite profiles.', 500, 'ICON', 'LEGENDARY', NULL, NULL, 'https://api.dicebear.com/9.x/avataaars/svg?seed=Lee'),

      ('66666666-6666-6666-6666-666666666666', 'Midnight Blue', 'A solid deep blue background for your profile.', 50, 'BACKGROUND', 'COMMON', '#1e3a8a', NULL, NULL),
      ('77777777-7777-7777-7777-777777777777', 'Sunset Glow', 'A beautiful warm gradient from orange to pink.', 250, 'BACKGROUND', 'EPIC', '#f59e0b', '#ec4899', NULL),

      ('99999999-9999-9999-9999-999999999999', 'Starter Circle', 'A simple bronze frame for beginners.', 75, 'FRAME', 'COMMON', NULL, NULL, '/images/frames/frame_1.png'),
      ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Silver Shield', 'A sleek silver border to protect your avatar.', 225, 'FRAME', 'RARE', NULL, NULL, '/images/frames/frame_2.png'),
      ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'Royal Gold', 'The ultimate golden frame for champions.', 600, 'FRAME', 'LEGENDARY', NULL, NULL, '/images/frames/frame_3.png');