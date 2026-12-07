<?php require_once __DIR__.'/helpers.php';$u=require_auth();db()->prepare('DELETE FROM auth_tokens WHERE token_hash=?')->execute([hash('sha256',bearer())]);json_response(true,'Signed out.');
