// Supabase JS v2 via CDN.
const supabaseClient = window.elvanoReady() ? window.supabase.createClient(window.ELVANO_CONFIG.supabaseUrl, window.ELVANO_CONFIG.supabaseAnonKey) : null;
