<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class ScanHistory extends Model
{
    protected $fillable = [
        'scan_type',
        'scanned_content',
        'risk_level',
        'risk_score',
        'explanation',
        'warning_reasons',
    ];

    protected $casts = [
        'risk_score' => 'integer',
        'warning_reasons' => 'array',
    ];
}
