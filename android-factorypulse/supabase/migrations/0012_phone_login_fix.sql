-- PostgREST cannot resolve the 4-arg vs 5-arg overload of signup_profile;
-- the app always sends p_phone, so keep only the 5-arg version.
drop function if exists public.signup_profile(text, text, text, text);
