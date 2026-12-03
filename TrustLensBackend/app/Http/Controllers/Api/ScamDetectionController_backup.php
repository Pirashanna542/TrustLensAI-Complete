
<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class ScamDetectionController extends Controller
{
    public function analyzeMessage(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'message' => ['required', 'string', 'max:10000'],
        ]);

        $message = strtolower(trim($validated['message']));

        $score = 0;
        $reasons = [];

        $rules = [
            [
                'keywords' => [
                    'urgent',
                    'immediately',
                    'act now',
                    'limited time',
                    'account blocked',
                    'account suspended',
                    'verify now',
                    'final warning',
                    'your account will be closed',
                ],
                'score' => 20,
                'reason' => 'Urgent or threatening language detected.',
            ],
            [
                'keywords' => [
                    'you won',
                    'winner',
                    'congratulations',
                    'claim your prize',
                    'free gift',
                    'lottery',
                    'cash prize',
                    'lucky winner',
                    'reward waiting',
                ],
                'score' => 25,
                'reason' => 'Unexpected prize or reward claim detected.',
            ],
            [
                'keywords' => [
                    'password',
                    'otp',
                    'one time password',
                    'pin number',
                    'bank details',
                    'credit card details',
                    'security code',
                    'cvv',
                    'login credentials',
                ],
                'score' => 30,
                'reason' => 'Sensitive information requested.',
            ],
            [
                'keywords' => [
                    'send money',
                    'transfer money',
                    'pay a fee',
                    'processing fee',
                    'payment required',
                    'deposit money',
                    'pay now',
                    'claim fee',
                ],
                'score' => 25,
                'reason' => 'Unusual payment request detected.',
            ],
            [
                'keywords' => [
                    'click this link',
                    'click here',
                    'login here',
                    'verify your account',
                    'open this link',
                    'visit this website',
                    'update your account',
                ],
                'score' => 15,
                'reason' => 'Message encourages clicking a link or verifying an account.',
            ],
            [
                'keywords' => [
                    'share your otp',
                    'send your password',
                    'give me your pin',
                    'provide your bank details',
                ],
                'score' => 30,
                'reason' => 'Message requests confidential security information.',
            ],
        ];

        foreach ($rules as $rule) {
            foreach ($rule['keywords'] as $keyword) {
                if (str_contains($message, $keyword)) {
                    $score += $rule['score'];
                    $reasons[] = $rule['reason'];
                    break;
                }
            }
        }

        $score = min($score, 100);

        if ($score >= 60) {
            $riskLevel = 'HIGH';
            $explanation = 'Several suspicious indicators were detected. Treat this message with caution.';
        } elseif ($score >= 30) {
            $riskLevel = 'MEDIUM';
            $explanation = 'Some suspicious indicators were detected. Verify independently.';
        } else {
            $riskLevel = 'LOW';
            $explanation = 'Few known suspicious indicators were detected. This does not guarantee safety.';
        }

        return response()->json([
            'success' => true,
            'type' => 'message',
            'risk_level' => $riskLevel,
            'risk_score' => $score,
            'explanation' => $explanation,
            'warning_reasons' => $reasons,
        ]);
    }
}
