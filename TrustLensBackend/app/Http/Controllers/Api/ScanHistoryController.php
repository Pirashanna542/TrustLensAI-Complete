<?php
namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\ScanHistory;
use Illuminate\Http\JsonResponse;

class ScanHistoryController extends Controller
{
    public function index(): JsonResponse
    {
        $histories = ScanHistory::latest()
            ->get([
                'id',
                'scan_type',
                'scanned_content',
                'risk_level',
                'risk_score',
                'explanation',
                'warning_reasons',
                'created_at',
            ]);

        return response()->json([
            'success' => true,
            'total' => $histories->count(),
            'histories' => $histories,
        ]);
    }

    public function show(int $id): JsonResponse
    {
        $history = ScanHistory::find($id);

        if (!$history) {
            return response()->json([
                'success' => false,
                'message' => 'Scan history not found.',
            ], 404);
        }

        return response()->json([
            'success' => true,
            'history' => $history,
        ]);
    }

    public function destroy(int $id): JsonResponse
    {
        $history = ScanHistory::find($id);

        if (!$history) {
            return response()->json([
                'success' => false,
                'message' => 'Scan history not found.',
            ], 404);
        }

        $history->delete();

        return response()->json([
            'success' => true,
            'message' => 'Scan history deleted successfully.',
        ]);
    }
}
