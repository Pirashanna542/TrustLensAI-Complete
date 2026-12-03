<?php

use Illuminate\Http\Request;
use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\ScamDetectionController;

// Authenticated user API
Route::get('/user', function (Request $request) {
    return $request->user();
})->middleware('auth:sanctum');

// TrustLens AI - Message Analysis API
Route::post(
    '/analyze/message',
    [ScamDetectionController::class, 'analyzeMessage']
);
Route::post('/analyze/url', [ScamDetectionController::class, 'analyzeUrl']);
use App\Http\Controllers\Api\ScanHistoryController;
// Scan History API
Route::get('/scan-history', [ScanHistoryController::class, 'index']);

Route::get('/scan-history/{id}', [ScanHistoryController::class, 'show']);

Route::delete('/scan-history/{id}', [ScanHistoryController::class, 'destroy']);