-- Seed app-portal tiles for core nthNode ecosystem apps.
-- Uses INSERT...SELECT with WHERE EXISTS so the migration runs cleanly in
-- environments where oauth2_registered_client rows don't yet exist (FK constraint).

INSERT INTO client_ui_metadata (client_id, display_name, description, launch_url, icon, visible)
SELECT 'storefront',
       'nthNode',
       'Marketing site and customer portal',
       'https://nthnode.us',
       'storefront',
       true
WHERE EXISTS (SELECT 1 FROM oauth2_registered_client WHERE client_id = 'storefront')
ON CONFLICT (client_id) DO NOTHING;

INSERT INTO client_ui_metadata (client_id, display_name, description, launch_url, icon, visible)
SELECT 'sankhya',
       'Sankhya',
       'Analytics and event tracking platform',
       'https://sankhya.nthnode.us',
       'query_stats',
       true
WHERE EXISTS (SELECT 1 FROM oauth2_registered_client WHERE client_id = 'sankhya')
ON CONFLICT (client_id) DO NOTHING;
